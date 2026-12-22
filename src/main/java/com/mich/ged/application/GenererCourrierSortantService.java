package com.mich.ged.application;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.GenererCourrierSortantUseCase;
import com.mich.ged.domain.interfaces.out.ChronoGeneratorPort;
import com.mich.ged.domain.interfaces.out.ContactRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRelationRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.ProjetReponseRepositoryPort;
import com.mich.ged.domain.interfaces.out.TypeCourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.CourrierRelationModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.StatutReponse;
import com.mich.ged.domain.models.TypeCourrierModel;
import com.mich.ged.domain.models.TypeRelationCourrier;
import com.mich.ged.domain.models.UtilisateurModel;
import com.mich.ged.domain.models.VersionReponseModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class GenererCourrierSortantService implements GenererCourrierSortantUseCase {

    private final ProjetReponseRepositoryPort projetRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final TypeCourrierRepositoryPort typeCourrierRepo;
    private final ContactRepositoryPort contactRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final ChronoGeneratorPort chronoGenerator;
    private final CourrierDocumentService documentService;
    private final CourrierRelationRepositoryPort relationRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final VisaCircuitPolicy visaCircuitPolicy;
    private final CourrierSecurityService securityService;

    public GenererCourrierSortantService(ProjetReponseRepositoryPort projetRepo,
                                          CourrierRepositoryPort courrierRepo,
                                          TypeCourrierRepositoryPort typeCourrierRepo,
                                          ContactRepositoryPort contactRepo,
                                          UtilisateurRepositoryPort utilisateurRepo,
                                          ChronoGeneratorPort chronoGenerator,
                                          CourrierDocumentService documentService,
                                          CourrierRelationRepositoryPort relationRepo,
                                          JournalAuditPort journalAudit,
                                          NotificationPort notificationPort,
                                          VisaCircuitPolicy visaCircuitPolicy,
                                          CourrierSecurityService securityService) {
        this.projetRepo = projetRepo;
        this.courrierRepo = courrierRepo;
        this.typeCourrierRepo = typeCourrierRepo;
        this.contactRepo = contactRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.chronoGenerator = chronoGenerator;
        this.documentService = documentService;
        this.relationRepo = relationRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.visaCircuitPolicy = visaCircuitPolicy;
        this.securityService = securityService;
    }

    @Override
    @Transactional
    public CourrierModel genererDepuisProjet(Long idProjetReponse, GenererSortantCommand command, String nomUtilisateur) {
        ProjetReponseModel projet = projetRepo.findById(idProjetReponse)
            .orElseThrow(() -> new EntityNotFoundException("Projet de réponse introuvable"));

        if (projet.statut() != StatutReponse.VALIDE) {
            throw new IllegalArgumentException("Le projet de réponse doit être validé avant de générer un courrier sortant");
        }

        CourrierModel entrant = projet.courrier();
        if (entrant == null) {
            throw new EntityNotFoundException("Courrier d'origine introuvable");
        }
        if (entrant.sens() != SensCourrier.ENTRANT) {
            throw new IllegalArgumentException("Seul un courrier entrant peut générer un courrier sortant");
        }
        securityService.verifierDroitActionTraitement(entrant.idCourrier(), nomUtilisateur);

        // Vérification des visas : circuit complet et au moins un visa hiérarchique.
        visaCircuitPolicy.verifierCircuitValide(entrant.idCourrier());

        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        TypeCourrierModel type = resoudreTypeSortant(command != null ? command.idTypeCourrier() : null);

        ContactModel destinataire = null;
        if (command != null && command.idDestinataire() != null) {
            destinataire = contactRepo.findById(command.idDestinataire())
                .orElseThrow(() -> new EntityNotFoundException("Destinataire introuvable"));
        } else {
            destinataire = entrant.expediteur();
        }

        LocalDate dateCourrier = LocalDate.now();
        String numeroChrono = chronoGenerator.genererNumero(SensCourrier.SORTANT, dateCourrier.getYear());
        LocalDateTime maintenant = LocalDateTime.now();

        String objet = command != null && command.objet() != null && !command.objet().isBlank()
            ? command.objet().trim()
            : "Réponse à " + entrant.numeroChrono() + " — " + entrant.objet();

        CourrierModel sortant = new CourrierModel(
            null,
            numeroChrono,
            SensCourrier.SORTANT,
            objet,
            type,
            null,
            destinataire,
            dateCourrier,
            maintenant,
            calculerEcheance(dateCourrier, type.delaiTraitementJours()),
            entrant.priorite() != null ? entrant.priorite() : Priorite.NORMALE,
            entrant.confidentialite() != null ? entrant.confidentialite() : Confidentialite.INTERNE,
            StatutCourrier.A_ENVOYER,
            acteur.service(),
            acteur,
            acteur,
            entrant.classification(),
            entrant.numeroChrono(),
            maintenant,
            maintenant,
            maintenant,
            null,
            null
        );

        CourrierModel saved = courrierRepo.save(sortant);

        // Copier le contenu du projet validé dans le corps du sortant
        ProjetReponseModel contenuSortant = projetRepo.save(new ProjetReponseModel(
            null, saved, projet.contenuHtml(), projet.contenuTexte(),
            StatutReponse.VALIDE, acteur, 1, maintenant, maintenant
        ));
        projetRepo.saveVersion(new VersionReponseModel(
            null, contenuSortant.idProjetReponse(), 1,
            projet.contenuHtml(), projet.contenuTexte(), acteur, maintenant
        ));

        // Déplacer les annexes de la réponse vers le courrier sortant
        documentService.deplacerAnnexesReponse(entrant.idCourrier(), saved.idCourrier());

        // Créer la relation "en réponse à"
        if (!relationRepo.exists(entrant.idCourrier(), saved.idCourrier(), TypeRelationCourrier.REPONSE_A)) {
            relationRepo.save(new CourrierRelationModel(
                null,
                entrant.idCourrier(),
                saved.idCourrier(),
                TypeRelationCourrier.REPONSE_A,
                acteur.idUtilisateur(),
                maintenant
            ));
        }

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "GENERER_COURRIER_SORTANT", "COURRIER", saved.idCourrier(),
            "Génération du courrier sortant " + saved.numeroChrono() + " en réponse à " + entrant.numeroChrono(),
            maintenant
        ));

        notifier(entrant.agentResponsable(), acteur,
            "Un courrier sortant (" + saved.numeroChrono() + ") a été généré en réponse à " + entrant.numeroChrono() + ".", saved.idCourrier());

        return saved;
    }

    private TypeCourrierModel resoudreTypeSortant(Long idTypeCourrier) {
        TypeCourrierModel type;
        if (idTypeCourrier != null) {
            type = typeCourrierRepo.findById(idTypeCourrier)
                .orElseThrow(() -> new EntityNotFoundException("Type de courrier introuvable"));
        } else {
            type = typeCourrierRepo.findByCode("SORTANT")
                .orElseThrow(() -> new EntityNotFoundException("Type de courrier sortant introuvable"));
        }
        if (type.sens() != null && type.sens() != SensCourrier.SORTANT) {
            throw new IllegalArgumentException("Le type de courrier sélectionné n'est pas un type sortant");
        }
        return type;
    }

    private LocalDate calculerEcheance(LocalDate dateCourrier, Integer delaiJours) {
        if (delaiJours == null || delaiJours <= 0) {
            return null;
        }
        return dateCourrier.plusDays(delaiJours);
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(null, destinataire, service, message, LocalDateTime.now(), false, "COURRIER", "COURRIER", idCourrier));
    }
}
