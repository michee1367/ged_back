package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.GererVisaUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.interfaces.out.VisaRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;
import com.mich.ged.domain.models.VisaModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class VisaService implements GererVisaUseCase {

    private static final Set<String> STATUTS_AUTORISES = Set.of("EN_ATTENTE", "VISE", "REFUSE");

    private final VisaRepositoryPort visaRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;
    private final VisaCircuitPolicy visaCircuitPolicy;

    public VisaService(VisaRepositoryPort visaRepo,
                       CourrierRepositoryPort courrierRepo,
                       UtilisateurRepositoryPort utilisateurRepo,
                       JournalAuditPort journalAudit,
                       NotificationPort notificationPort,
                       CourrierSecurityService securityService,
                       VisaCircuitPolicy visaCircuitPolicy) {
        this.visaRepo = visaRepo;
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
        this.visaCircuitPolicy = visaCircuitPolicy;
    }

    @Override
    @Transactional
    public List<VisaModel> demander(Long idCourrier, List<Long> idSignataires, String nomUtilisateur) {
        securityService.verifierAccesLecture(idCourrier, nomUtilisateur);
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        if (acteur.roles() != null && acteur.roles().contains(TypeRole.ADMINISTRATEUR)) {
            throw new SecurityException("L'administrateur dispose d'un accès en lecture seule et ne peut pas demander un visa.");
        }
        Long idServiceTraitant = courrier.serviceTraitant() != null ? courrier.serviceTraitant().idService() : null;

        List<VisaModel> result = new ArrayList<>();
        int ordre = 1;
        LocalDateTime maintenant = LocalDateTime.now();

        for (Long idSignataire : idSignataires) {
            UtilisateurModel signataire = utilisateurRepo.findById(idSignataire)
                .orElseThrow(() -> new EntityNotFoundException("Signataire introuvable: " + idSignataire));

            if (!visaCircuitPolicy.estChefHabilite(signataire, idServiceTraitant)) {
                throw new IllegalArgumentException("Le signataire du visa doit être un chef du service traitant ou d'un service parent.");
            }

            VisaModel visa = new VisaModel(
                null, courrier, signataire, ordre++, "EN_ATTENTE", null, null
            );
            VisaModel saved = visaRepo.save(visa);
            result.add(saved);

            notificationPort.envoyerNotification(new NotificationModel(null, signataire, signataire.service(),
                "Nouveau visa demandé pour le courrier " + courrier.numeroChrono(), maintenant, false,
                "VISA_DEMANDE", "COURRIER", idCourrier));
        }

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "DEMANDE_VISA", "COURRIER", idCourrier,
            "Demande de circuit de visa (" + result.size() + " signataires)", maintenant
        ));

        return result;
    }

    @Override
    @Transactional
    public VisaModel viser(Long idVisa, String statut, String commentaire, String nomUtilisateur) {
        VisaModel visa = visaRepo.findById(idVisa)
            .orElseThrow(() -> new EntityNotFoundException("Visa introuvable"));
        securityService.verifierAccesLecture(visa.courrier().idCourrier(), nomUtilisateur);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        Long idServiceTraitant = visa.courrier().serviceTraitant() != null ? visa.courrier().serviceTraitant().idService() : null;
        if (!visaCircuitPolicy.estChefHabilite(acteur, idServiceTraitant)) {
            throw new SecurityException("Seul un chef habilité du service traitant ou d'un service parent peut viser ce courrier.");
        }

        if (visa.signataire() == null || !Objects.equals(visa.signataire().idUtilisateur(), acteur.idUtilisateur())) {
            throw new IllegalArgumentException("Seul le signataire désigné peut donner ou refuser son visa.");
        }

        if (acteur.roles() != null && acteur.roles().contains(TypeRole.ADMINISTRATEUR)) {
            throw new SecurityException("L'administrateur dispose d'un accès en lecture seule et ne peut pas viser un courrier.");
        }

        String statutNormalise = statut == null ? "" : statut.trim().toUpperCase(Locale.ROOT);
        if (!STATUTS_AUTORISES.contains(statutNormalise)) {
            throw new IllegalArgumentException("Statut de visa invalide. Valeurs autorisées : EN_ATTENTE, VISE, REFUSE.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        VisaModel misAJour = new VisaModel(
            visa.idVisa(), visa.courrier(), visa.signataire(), visa.ordre(),
            statutNormalise, commentaire, maintenant
        );

        VisaModel saved = visaRepo.save(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "VISER_COURRIER", "COURRIER", saved.courrier().idCourrier(),
            "Visa " + statut + " pour le courrier " + saved.courrier().numeroChrono(), maintenant
        ));

        String msg = "Visa " + statut + " pour le courrier " + saved.courrier().numeroChrono() + (commentaire != null && !commentaire.isBlank() ? " : " + commentaire : "");
        notifier(saved.courrier().agentResponsable(), acteur, msg, saved.courrier().idCourrier());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VisaModel> listerParCourrier(Long idCourrier) {
        return visaRepo.findByCourrier(idCourrier);
    }

    @Override
    @Transactional
    public void supprimer(Long idVisa, String nomUtilisateur) {
        VisaModel visa = visaRepo.findById(idVisa)
            .orElseThrow(() -> new EntityNotFoundException("Visa introuvable"));
        CourrierModel courrier = courrierRepo.findById(visa.courrier().idCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        securityService.verifierDroitActionTraitement(courrier.idCourrier(), nomUtilisateur);

        if (courrier.statut() == com.mich.ged.domain.models.StatutCourrier.ENVOYE || courrier.statut() == com.mich.ged.domain.models.StatutCourrier.CLOTURE) {
            throw new IllegalStateException("Impossible de supprimer un visa sur un courrier envoyé ou clôturé.");
        }
        Long serviceActeur = (acteur.service() != null) ? acteur.service().idService() : null;
        Long serviceCreateur = (courrier.createur() != null && courrier.createur().service() != null) ? courrier.createur().service().idService() : null;
        if (serviceActeur == null || serviceCreateur == null || !Objects.equals(serviceActeur, serviceCreateur)) {
            throw new SecurityException("Seul le service créateur du courrier peut supprimer un visa.");
        }

        visaRepo.deleteById(idVisa);
        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "SUPPRESSION_VISA", "COURRIER", courrier.idCourrier(),
            "Suppression du visa #" + idVisa + " du courrier " + courrier.numeroChrono(), LocalDateTime.now()
        ));
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(
            null, destinataire, service, message, LocalDateTime.now(), false,
            "VISA_STATUT", "COURRIER", idCourrier
        ));
    }
}
