package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.TraiterCourrierUseCase;
import com.mich.ged.domain.interfaces.out.ClassificationRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.DocumentRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.ClassificationNodeModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.StatutDocumentaire;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class TraitementCourrierService implements TraiterCourrierUseCase {

    private final CourrierRepositoryPort courrierRepo;
    private final ClassificationRepositoryPort classificationRepo;
    private final DocumentRepositoryPort documentRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;

    public TraitementCourrierService(CourrierRepositoryPort courrierRepo,
                                       ClassificationRepositoryPort classificationRepo,
                                       DocumentRepositoryPort documentRepo,
                                       UtilisateurRepositoryPort utilisateurRepo,
                                       JournalAuditPort journalAudit,
                                       NotificationPort notificationPort,
                                       CourrierSecurityService securityService) {
        this.courrierRepo = courrierRepo;
        this.classificationRepo = classificationRepo;
        this.documentRepo = documentRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
    }

    @Override
    @Transactional
    public CourrierModel traiter(Long idCourrier, String nomUtilisateur) {
        securityService.verifierDroitActionTraitement(idCourrier, nomUtilisateur);
        UtilisateurModel acteur = acteur(nomUtilisateur);
        CourrierModel courrier = courrier(idCourrier);
        assurerModifiable(courrier);

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel misAJour = modifierCourrier(courrier, StatutCourrier.EN_TRAITEMENT, courrier.classification(), acteur, maintenant);
        CourrierModel saved = courrierRepo.update(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "TRAITEMENT_COURRIER", "COURRIER", saved.idCourrier(),
            "Prise en traitement du courrier " + saved.numeroChrono(), maintenant
        ));

        notifier(courrier.agentResponsable(), acteur, "Le courrier " + saved.numeroChrono() + " est en cours de traitement.", saved.idCourrier());
        return saved;
    }

    @Override
    @Transactional
    public CourrierModel classer(Long idCourrier, Long idClassification, String nomUtilisateur) {
        securityService.verifierDroitActionTraitement(idCourrier, nomUtilisateur);
        UtilisateurModel acteur = acteur(nomUtilisateur);
        CourrierModel courrier = courrier(idCourrier);
        ClassificationNodeModel classification = classificationRepo.findById(idClassification)
            .orElseThrow(() -> new EntityNotFoundException("Nœud de classement introuvable"));
        if (Boolean.FALSE.equals(classification.actif())) {
            throw new IllegalArgumentException("Le nœud de classement est inactif");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel misAJour = modifierCourrier(courrier, courrier.statut(), classification, acteur, maintenant);
        CourrierModel saved = courrierRepo.update(misAJour);

        reclasserDocumentsCourrier(idCourrier, classification, acteur, maintenant);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "CLASSEMENT_COURRIER", "COURRIER", saved.idCourrier(),
            "Classement du courrier " + saved.numeroChrono() + " dans le nœud " + classification.code() + " - " + classification.libelle(), maintenant
        ));

        return saved;
    }

    @Override
    @Transactional
    public CourrierModel changerStatut(Long idCourrier, StatutCourrier statut, String nomUtilisateur) {
        if (statut == null) {
            throw new IllegalArgumentException("Le nouveau statut est obligatoire");
        }
        UtilisateurModel acteur = acteur(nomUtilisateur);
        CourrierModel courrier = courrier(idCourrier);
        assurerModifiable(courrier);

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel misAJour = modifierCourrier(courrier, statut, courrier.classification(), acteur, maintenant);
        CourrierModel saved = courrierRepo.update(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "CHANGEMENT_STATUT_COURRIER", "COURRIER", saved.idCourrier(),
            "Changement de statut du courrier " + saved.numeroChrono() + " vers " + statut, maintenant
        ));

        return saved;
    }

    private CourrierModel modifierCourrier(CourrierModel c, StatutCourrier statut, ClassificationNodeModel classification, UtilisateurModel acteur, LocalDateTime maintenant) {
        return new CourrierModel(
            c.idCourrier(), c.numeroChrono(), c.sens(), c.objet(), c.typeCourrier(),
            c.expediteur(), c.destinataire(), c.dateCourrier(), c.dateArrivee(), c.echeance(),
            c.priorite(), c.confidentialite(), statut, c.serviceTraitant(), acteur, classification,
            c.referenceExterne(), c.dateCreation(), maintenant, c.visiteurExterne()
        );
    }

    private void reclasserDocumentsCourrier(Long idCourrier, ClassificationNodeModel classification, UtilisateurModel acteur, LocalDateTime maintenant) {
        List<DocumentModel> documents = documentRepo.findByCourrierId(idCourrier, 1, 500).content();
        for (DocumentModel document : documents) {
            if (document.statutDocumentaire() == StatutDocumentaire.ARCHIVE) continue;
            DocumentModel misAJour = new DocumentModel(
                document.idDocument(),
                document.nomFichier(),
                document.cheminStockage(),
                document.dateAjout(),
                document.format(),
                document.dossier(),
                document.idCourrier(),
                document.typeDocument(),
                classification,
                document.origine(),
                document.statutDocumentaire(),
                document.confidentialite(),
                document.auteur(),
                document.serviceProprietaire(),
                document.description(),
                document.motsCles(),
                document.hashSha256(),
                document.dateVersement(),
                document.dateArchivage()
            );
            documentRepo.save(misAJour);
            journalAudit.enregistrer(new JournalAuditModel(
                null, acteur != null ? acteur.idUtilisateur() : null, "CLASSIFICATION_DOCUMENT", "DOCUMENT", document.idDocument(),
                "Classement du document dans le nœud " + classification.code() + " via courrier " + idCourrier, maintenant
            ));
        }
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
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(null, destinataire, service, message, LocalDateTime.now(), false, "COURRIER", "COURRIER", idCourrier));
    }
}
