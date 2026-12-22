package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.ValiderCourrierUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ValidationCourrierService implements ValiderCourrierUseCase {

    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;

    public ValidationCourrierService(CourrierRepositoryPort courrierRepo,
                                     UtilisateurRepositoryPort utilisateurRepo,
                                     JournalAuditPort journalAudit,
                                     NotificationPort notificationPort,
                                     CourrierSecurityService securityService) {
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
    }

    @Override
    @Transactional
    public CourrierModel valider(Long idCourrier, String nomUtilisateur) {
        securityService.verifierAccesEcriture(idCourrier, nomUtilisateur);
        UtilisateurModel acteur = acteur(nomUtilisateur);
        CourrierModel courrier = courrier(idCourrier);
        assurerModifiable(courrier);

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel saved = courrierRepo.update(changerStatut(courrier, StatutCourrier.VALIDE, acteur, maintenant));

        journalAudit.enregistrer(new JournalAuditModel(
            null,
            acteur.idUtilisateur(),
            "VALIDATION_COURRIER",
            "COURRIER",
            saved.idCourrier(),
            "Validation du courrier " + saved.numeroChrono(),
            maintenant
        ));

        notifier(courrier.agentResponsable(), acteur,
            "Le courrier " + saved.numeroChrono() + " a été validé.", saved.idCourrier());

        return saved;
    }

    @Override
    @Transactional
    public CourrierModel rejeter(Long idCourrier, String motif, String nomUtilisateur) {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif de rejet est obligatoire");
        }
        securityService.verifierAccesEcriture(idCourrier, nomUtilisateur);
        UtilisateurModel acteur = acteur(nomUtilisateur);
        CourrierModel courrier = courrier(idCourrier);
        assurerModifiable(courrier);

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel saved = courrierRepo.update(changerStatut(courrier, StatutCourrier.REJETE, acteur, maintenant));

        journalAudit.enregistrer(new JournalAuditModel(
            null,
            acteur.idUtilisateur(),
            "REJET_COURRIER",
            "COURRIER",
            saved.idCourrier(),
            "Rejet du courrier " + saved.numeroChrono() + " : " + motif.trim(),
            maintenant
        ));

        notifier(courrier.agentResponsable(), acteur,
            "Le courrier " + saved.numeroChrono() + " a été rejeté : " + motif.trim(), saved.idCourrier());

        return saved;
    }

    private CourrierModel changerStatut(CourrierModel courrier,
                                        StatutCourrier statut,
                                        UtilisateurModel acteur,
                                        LocalDateTime maintenant) {
        return new CourrierModel(
            courrier.idCourrier(),
            courrier.numeroChrono(),
            courrier.sens(),
            courrier.objet(),
            courrier.typeCourrier(),
            courrier.expediteur(),
            courrier.destinataire(),
            courrier.dateCourrier(),
            courrier.dateArrivee(),
            courrier.echeance(),
            courrier.priorite(),
            courrier.confidentialite(),
            statut,
            courrier.serviceTraitant(),
            acteur,
            courrier.createur(),
            courrier.classification(),
            courrier.referenceExterne(),
            courrier.dateCreation(),
            maintenant,
            maintenant,
            courrier.derniereRelanceAt(),
            courrier.visiteurExterne()
        );
    }

    private void assurerModifiable(CourrierModel courrier) {
        if (courrier.statut() == StatutCourrier.CLOTURE || courrier.statut() == StatutCourrier.ENVOYE) {
            throw new IllegalArgumentException("Ce courrier ne peut plus être modifié");
        }
    }

    private UtilisateurModel acteur(String nomUtilisateur) {
        return utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
    }

    private CourrierModel courrier(Long idCourrier) {
        return courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) {
            return;
        }
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) {
            return;
        }
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(null, destinataire, service, message, LocalDateTime.now(), false, "COURRIER", "COURRIER", idCourrier));
    }
}
