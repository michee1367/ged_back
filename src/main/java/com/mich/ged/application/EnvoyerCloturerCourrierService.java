package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.EnvoyerCloturerCourrierUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.DocumentRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.TransfertCourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class EnvoyerCloturerCourrierService implements EnvoyerCloturerCourrierUseCase {

    private final CourrierRepositoryPort courrierRepo;
    private final DocumentRepositoryPort documentRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;
    private final VisaCircuitPolicy visaCircuitPolicy;
    private final TransfertCourrierRepositoryPort transfertRepo;

    public EnvoyerCloturerCourrierService(CourrierRepositoryPort courrierRepo,
                                          DocumentRepositoryPort documentRepo,
                                          UtilisateurRepositoryPort utilisateurRepo,
                                          JournalAuditPort journalAudit,
                                          NotificationPort notificationPort,
                                          CourrierSecurityService securityService,
                                          VisaCircuitPolicy visaCircuitPolicy,
                                          TransfertCourrierRepositoryPort transfertRepo) {
        this.courrierRepo = courrierRepo;
        this.documentRepo = documentRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
        this.visaCircuitPolicy = visaCircuitPolicy;
        this.transfertRepo = transfertRepo;
    }

    @Override
    @Transactional
    public CourrierModel envoyer(Long idCourrier, String nomUtilisateur) {
        verifierPasDeTransfertActif(idCourrier);
        securityService.verifierDroitActionTraitement(idCourrier, nomUtilisateur);
        visaCircuitPolicy.verifierCircuitValide(idCourrier);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel misAJour = new CourrierModel(
            courrier.idCourrier(), courrier.numeroChrono(), courrier.sens(), courrier.objet(),
            courrier.typeCourrier(), courrier.expediteur(), courrier.destinataire(), courrier.dateCourrier(),
            courrier.dateArrivee(), courrier.echeance(), courrier.priorite(), courrier.confidentialite(),
            StatutCourrier.ENVOYE, courrier.serviceTraitant(), acteur, courrier.createur(), courrier.classification(),
            courrier.referenceExterne(), courrier.dateCreation(), maintenant, maintenant, courrier.derniereRelanceAt(), courrier.visiteurExterne()
        );

        CourrierModel saved = courrierRepo.update(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "ENVOI_COURRIER", "COURRIER", saved.idCourrier(),
            "Envoi effectif du courrier " + saved.numeroChrono(), maintenant
        ));

        notifier(courrier.agentResponsable(), acteur, "Le courrier " + saved.numeroChrono() + " a été envoyé.", saved.idCourrier());
        return saved;
    }

    @Override
    @Transactional
    public CourrierModel cloturer(Long idCourrier, String nomUtilisateur) {
        verifierPasDeTransfertActif(idCourrier);
        securityService.verifierDroitActionTraitement(idCourrier, nomUtilisateur);
        visaCircuitPolicy.verifierCircuitValide(idCourrier);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel misAJour = new CourrierModel(
            courrier.idCourrier(), courrier.numeroChrono(), courrier.sens(), courrier.objet(),
            courrier.typeCourrier(), courrier.expediteur(), courrier.destinataire(), courrier.dateCourrier(),
            courrier.dateArrivee(), courrier.echeance(), courrier.priorite(), courrier.confidentialite(),
            StatutCourrier.CLOTURE, courrier.serviceTraitant(), acteur, courrier.createur(), courrier.classification(),
            courrier.referenceExterne(), courrier.dateCreation(), maintenant, maintenant, courrier.derniereRelanceAt(), courrier.visiteurExterne()
        );

        CourrierModel saved = courrierRepo.update(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "CLOTURE_COURRIER", "COURRIER", saved.idCourrier(),
            "Clôture définitive du courrier " + saved.numeroChrono(), maintenant
        ));

        long aClasser = documentRepo.findByCourrierId(idCourrier, 1, 500).content().stream()
            .filter(d -> d.statutDocumentaire() == com.mich.ged.domain.models.StatutDocumentaire.A_CLASSER)
            .count();
        if (aClasser > 0) {
            notifier(courrier.agentResponsable(), acteur,
                "Documents à verser au GED suite à la clôture du courrier " + saved.numeroChrono() + ".", saved.idCourrier());
        }

        return saved;
    }

    private void verifierPasDeTransfertActif(Long idCourrier) {
        transfertRepo.findActifByCourrier(idCourrier).ifPresent(t -> {
            throw new IllegalStateException("Le courrier est en cours de transfert (" + t.statut() + ") : seul le service émetteur peut le clôturer après approbation.");
        });
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(null, destinataire, service, message, LocalDateTime.now(), false, "COURRIER", "COURRIER", idCourrier));
    }
}
