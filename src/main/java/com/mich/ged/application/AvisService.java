package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.GererAvisUseCase;
import com.mich.ged.domain.interfaces.out.AvisRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.AvisModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AvisService implements GererAvisUseCase {

    private final AvisRepositoryPort avisRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;

    public AvisService(AvisRepositoryPort avisRepo,
                       CourrierRepositoryPort courrierRepo,
                       UtilisateurRepositoryPort utilisateurRepo,
                       JournalAuditPort journalAudit,
                       NotificationPort notificationPort,
                       CourrierSecurityService securityService) {
        this.avisRepo = avisRepo;
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
    }

    @Override
    @Transactional
    public AvisModel demander(Long idCourrier, Long idDestinataire, String instruction, String nomUtilisateur) {
        securityService.verifierDroitAvis(idCourrier, nomUtilisateur);
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        UtilisateurModel destinataire = utilisateurRepo.findById(idDestinataire)
            .orElseThrow(() -> new EntityNotFoundException("Destinataire introuvable"));

        // Permet la sollicitation d'un membre du même service ou du service parent direct (remontée d'avis).
        Long serviceCourrier = courrier.serviceTraitant() != null ? courrier.serviceTraitant().idService() : null;
        Long serviceDest = destinataire.service() != null ? destinataire.service().idService() : null;
        Long parentServiceCourrier = (courrier.serviceTraitant() != null) ? courrier.serviceTraitant().idParent() : null;
        boolean memeService = serviceCourrier != null && Objects.equals(serviceCourrier, serviceDest);
        boolean parentDirect = parentServiceCourrier != null && Objects.equals(parentServiceCourrier, serviceDest);
        boolean serviceFilsDemandeur = acteur.service() != null && acteur.service().idParent() != null
            && serviceDest != null && Objects.equals(acteur.service().idParent(), serviceDest);
        if (!memeService && !parentDirect && !serviceFilsDemandeur) {
            throw new IllegalArgumentException("Avis autorisé uniquement vers le même service ou le service parent direct.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        AvisModel avis = new AvisModel(
            null, courrier, acteur, destinataire, instruction, null, maintenant, null, "DEMANDE"
        );

        AvisModel saved = avisRepo.save(avis);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "DEMANDE_AVIS", "COURRIER", idCourrier,
            "Demande d'avis adressée à " + destinataire.nom() + " " + destinataire.prenom(), maintenant
        ));

        notifier(destinataire, acteur, "Nouvelle demande d'avis sur le courrier " + courrier.numeroChrono(), idCourrier);
        return saved;
    }

    @Override
    @Transactional
    public AvisModel repondre(Long idAvis, String reponse, String nomUtilisateur) {
        AvisModel avis = avisRepo.findById(idAvis)
            .orElseThrow(() -> new EntityNotFoundException("Avis introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        securityService.verifierDroitAvis(avis.courrier().idCourrier(), nomUtilisateur);

        if (avis.destinataire() == null || !Objects.equals(avis.destinataire().idUtilisateur(), acteur.idUtilisateur())) {
            throw new IllegalArgumentException("Seul le destinataire désigné de cet avis peut y répondre.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        AvisModel misAJour = new AvisModel(
            avis.idAvis(), avis.courrier(), avis.demandeur(), avis.destinataire(),
            avis.instruction(), reponse, avis.dateDemande(), maintenant, "REPONDU"
        );

        AvisModel saved = avisRepo.save(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "REPONSE_AVIS", "COURRIER", saved.courrier().idCourrier(),
            "Réponse à la demande d'avis", maintenant
        ));

        notificationPort.envoyerNotification(new NotificationModel(null, saved.demandeur(), saved.demandeur() != null ? saved.demandeur().service() : null,
            "Réponse reçue pour la demande d'avis sur le courrier " + saved.courrier().numeroChrono(), maintenant, false,
            "AVIS_REPONDU", "COURRIER", saved.courrier().idCourrier()));
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvisModel> listerParCourrier(Long idCourrier) {
        return avisRepo.findByCourrier(idCourrier);
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(
            null, destinataire, service, message, LocalDateTime.now(), false,
            "AVIS_DEMANDE", "COURRIER", idCourrier
        ));
    }
}
