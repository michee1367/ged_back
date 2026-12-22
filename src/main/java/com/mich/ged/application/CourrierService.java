package com.mich.ged.application;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.dto.CourrierScope;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.EnregistrerCourrierUseCase;
import com.mich.ged.domain.interfaces.in.ModifierCourrierUseCase;
import com.mich.ged.domain.interfaces.in.RechercherCourrierUseCase;
import com.mich.ged.domain.interfaces.out.ChronoGeneratorPort;
import com.mich.ged.domain.interfaces.out.ClassificationRepositoryPort;
import com.mich.ged.domain.interfaces.out.ContactRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.TypeCourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.ClassificationNodeModel;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.TypeCourrierModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CourrierService implements EnregistrerCourrierUseCase, RechercherCourrierUseCase, ModifierCourrierUseCase {

    private static final Map<String, List<StatutCourrier>> BANNETTES = Map.of(
        "A_VALIDER", List.of(StatutCourrier.ENREGISTRE, StatutCourrier.EN_VALIDATION),
        "A_TRAITER", List.of(StatutCourrier.VALIDE, StatutCourrier.A_TRAITER, StatutCourrier.EN_TRAITEMENT),
        "A_ENVOYER", List.of(StatutCourrier.A_ENVOYER),
        "EN_ATTENTE", List.of(StatutCourrier.EN_ATTENTE),
        "CLOTURES", List.of(StatutCourrier.CLOTURE, StatutCourrier.ENVOYE)
    );

    private final CourrierRepositoryPort courrierRepo;
    private final TypeCourrierRepositoryPort typeCourrierRepo;
    private final ContactRepositoryPort contactRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final ChronoGeneratorPort chronoGenerator;
    private final JournalAuditPort journalAudit;
    private final ClassificationRepositoryPort classificationRepo;

    public CourrierService(CourrierRepositoryPort courrierRepo,
                           TypeCourrierRepositoryPort typeCourrierRepo,
                           ContactRepositoryPort contactRepo,
                           UtilisateurRepositoryPort utilisateurRepo,
                           ChronoGeneratorPort chronoGenerator,
                           JournalAuditPort journalAudit,
                           ClassificationRepositoryPort classificationRepo) {
        this.courrierRepo = courrierRepo;
        this.typeCourrierRepo = typeCourrierRepo;
        this.contactRepo = contactRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.chronoGenerator = chronoGenerator;
        this.journalAudit = journalAudit;
        this.classificationRepo = classificationRepo;
    }

    @Override
    @Transactional
    public CourrierModel enregistrer(EnregistrerCourrierCommand command, String nomUtilisateur) {
        UtilisateurModel utilisateur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        UtilisateurModel responsable = command.idAgentResponsable() != null
            ? utilisateurRepo.findById(command.idAgentResponsable()).orElseThrow(() -> new EntityNotFoundException("Responsable introuvable"))
            : utilisateur;
        if (responsable.service() == null || utilisateur.service() == null || !Objects.equals(responsable.service().idService(), utilisateur.service().idService())) {
            throw new IllegalArgumentException("Le responsable doit appartenir au service traitant");
        }

        TypeCourrierModel type = typeCourrierRepo.findById(command.idTypeCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Type de courrier introuvable"));

        if (!type.estActif()) {
            throw new IllegalArgumentException("Le type de courrier est inactif");
        }
        if (type.sens() != null && command.sens() != null && type.sens() != command.sens()) {
            throw new IllegalArgumentException("Le sens du courrier est incompatible avec son type");
        }

        ContactModel expediteur = null;
        if (command.idExpediteur() != null) {
            expediteur = contactRepo.findById(command.idExpediteur())
                .orElseThrow(() -> new EntityNotFoundException("Expéditeur introuvable"));
        }

        ContactModel destinataire = null;
        if (command.idDestinataire() != null) {
            destinataire = contactRepo.findById(command.idDestinataire())
                .orElseThrow(() -> new EntityNotFoundException("Destinataire introuvable"));
        }

        UtilisateurModel visiteurExterne = null;
        if (command.idVisiteurExterne() != null) {
            visiteurExterne = utilisateurRepo.findById(command.idVisiteurExterne())
                .orElseThrow(() -> new EntityNotFoundException("Compte visiteur introuvable"));
            if (visiteurExterne.roles() == null || !visiteurExterne.roles().contains(TypeRole.VISIT)) {
                throw new IllegalArgumentException("Le compte sélectionné n'est pas un compte visiteur.");
            }
            if (!Boolean.TRUE.equals(visiteurExterne.actif())) {
                throw new IllegalArgumentException("Le compte visiteur n'est pas actif.");
            }
        }

        if (command.sens() != SensCourrier.ENTRANT && visiteurExterne != null) {
            throw new IllegalArgumentException("Le visiteur externe ne concerne que les courriers entrants.");
        }

        LocalDate dateCourrier = command.dateCourrier() != null ? command.dateCourrier() : LocalDate.now();
        String numeroChrono = chronoGenerator.genererNumero(command.sens(), dateCourrier.getYear());
        LocalDateTime maintenant = LocalDateTime.now();

        LocalDate echeance = command.echeance() != null
            ? command.echeance()
            : calculerEcheance(dateCourrier, type.delaiTraitementJours());

        ClassificationNodeModel classification = resoudreClassification(command.idClassification(), command.sens(), dateCourrier.getYear());

        CourrierModel courrier = new CourrierModel(
            null,
            numeroChrono,
            command.sens(),
            command.objet().trim(),
            type,
            expediteur,
            destinataire,
            dateCourrier,
            maintenant,
            echeance,
            command.priorite() != null ? command.priorite() : Priorite.NORMALE,
            command.confidentialite() != null ? command.confidentialite() : Confidentialite.INTERNE,
            StatutCourrier.ENREGISTRE,
            utilisateur.service(),
            responsable,
            utilisateur,
            classification,
            command.referenceExterne(),
            maintenant,
            null,
            maintenant,
            null,
            visiteurExterne
        );

        CourrierModel saved = courrierRepo.save(courrier);

        journalAudit.enregistrer(new JournalAuditModel(
            null,
            utilisateur.idUtilisateur(),
            "ENREGISTREMENT_COURRIER",
            "COURRIER",
            saved.idCourrier(),
            "Création du courrier " + saved.numeroChrono(),
            maintenant
        ));

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public CourrierModel un(Long idCourrier) {
        return courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> tous(CourrierScope scope, int page, int perPage) {
        PagedResult<CourrierModel> res = courrierRepo.findAll(scope, page, perPage);
        // filtrage confidentialité fine (CONFIDENTIEL/RESTREINT) par courrier
        // NB: fait côté service car dépend des avis DEMANDE
        return res;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> rechercher(CourrierQuery query, CourrierScope scope) {
        return courrierRepo.rechercher(
            query.sens(),
            query.statut(),
            query.priorite(),
            query.idService(),
            query.idTypeCourrier(),
            query.dateDebut(),
            query.dateFin(),
            query.recherche(),
            scope,
            query.page(),
            query.perPage()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> bannette(String code, CourrierScope scope, int page, int perPage) {
        List<StatutCourrier> statuts = statutsDeBannette(code);
        return courrierRepo.findByStatuts(statuts, scope, page, perPage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BannetteCompteur> bannettes(CourrierScope scope) {
        return List.of(
            new BannetteCompteur("A_VALIDER", courrierRepo.countByStatuts(BANNETTES.get("A_VALIDER"), scope)),
            new BannetteCompteur("A_TRAITER", courrierRepo.countByStatuts(BANNETTES.get("A_TRAITER"), scope)),
            new BannetteCompteur("A_ENVOYER", courrierRepo.countByStatuts(BANNETTES.get("A_ENVOYER"), scope)),
            new BannetteCompteur("EN_ATTENTE", courrierRepo.countByStatuts(BANNETTES.get("EN_ATTENTE"), scope)),
            new BannetteCompteur("CLOTURES", courrierRepo.countByStatuts(BANNETTES.get("CLOTURES"), scope))
        );
    }

    private List<StatutCourrier> statutsDeBannette(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Code de bannette obligatoire");
        }
        List<StatutCourrier> statuts = BANNETTES.get(code.trim().toUpperCase());
        if (statuts == null) {
            throw new IllegalArgumentException("Bannette inconnue: " + code);
        }
        return statuts;
    }

    private LocalDate calculerEcheance(LocalDate dateCourrier, Integer delaiJours) {
        if (delaiJours == null || delaiJours <= 0) {
            return null;
        }
        return dateCourrier.plusDays(delaiJours);
    }


    @Override
    @Transactional
    public CourrierModel modifier(Long idCourrier, EnregistrerCourrierCommand command, String nomUtilisateur) {
        CourrierModel existant = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        if (existant.statut() == StatutCourrier.CLOTURE || existant.statut() == StatutCourrier.ENVOYE) {
            throw new IllegalArgumentException("Ce courrier ne peut plus être modifié");
        }
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
        // droit d'écriture vérifié par le contrôleur via securityService

        TypeCourrierModel type = typeCourrierRepo.findById(command.idTypeCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Type de courrier introuvable"));
        if (!type.estActif()) throw new IllegalArgumentException("Le type de courrier est inactif");
        if (type.sens() != null && command.sens() != null && type.sens() != command.sens()) {
            throw new IllegalArgumentException("Le sens du courrier est incompatible avec son type");
        }

        ContactModel expediteur = command.idExpediteur() != null
            ? contactRepo.findById(command.idExpediteur()).orElseThrow(() -> new EntityNotFoundException("Expéditeur introuvable"))
            : null;
        ContactModel destinataire = command.idDestinataire() != null
            ? contactRepo.findById(command.idDestinataire()).orElseThrow(() -> new EntityNotFoundException("Destinataire introuvable"))
            : null;

        UtilisateurModel visiteurExterne = null;
        if (command.idVisiteurExterne() != null) {
            visiteurExterne = utilisateurRepo.findById(command.idVisiteurExterne())
                .orElseThrow(() -> new EntityNotFoundException("Compte visiteur introuvable"));
            if (visiteurExterne.roles() == null || !visiteurExterne.roles().contains(TypeRole.VISIT)) {
                throw new IllegalArgumentException("Le compte sélectionné n'est pas un compte visiteur.");
            }
            if (!Boolean.TRUE.equals(visiteurExterne.actif())) {
                throw new IllegalArgumentException("Le compte visiteur n'est pas actif.");
            }
        }
        if (command.sens() != SensCourrier.ENTRANT && visiteurExterne != null) {
            throw new IllegalArgumentException("Le visiteur externe ne concerne que les courriers entrants.");
        }

        UtilisateurModel responsable = command.idAgentResponsable() != null
            ? utilisateurRepo.findById(command.idAgentResponsable()).orElseThrow(() -> new EntityNotFoundException("Responsable introuvable"))
            : existant.agentResponsable();
        if (responsable != null && existant.serviceTraitant() != null && responsable.service() != null
            && !Objects.equals(responsable.service().idService(), existant.serviceTraitant().idService())) {
            throw new IllegalArgumentException("Le responsable doit appartenir au service traitant");
        }

        LocalDate dateCourrier = command.dateCourrier() != null ? command.dateCourrier() : existant.dateCourrier();
        LocalDate echeance = command.echeance() != null
            ? command.echeance()
            : (existant.echeance() != null ? existant.echeance() : calculerEcheance(dateCourrier != null ? dateCourrier : LocalDate.now(), type.delaiTraitementJours()));
        ClassificationNodeModel classification = resoudreClassification(command.idClassification(), command.sens(), (dateCourrier != null ? dateCourrier : LocalDate.now()).getYear());
        LocalDateTime maintenant = LocalDateTime.now();

        CourrierModel maj = new CourrierModel(
            existant.idCourrier(),
            existant.numeroChrono(),
            command.sens(),
            command.objet().trim(),
            type,
            expediteur,
            destinataire,
            dateCourrier,
            existant.dateArrivee(),
            echeance,
            command.priorite() != null ? command.priorite() : Priorite.NORMALE,
            command.confidentialite() != null ? command.confidentialite() : Confidentialite.INTERNE,
            existant.statut(),
            existant.serviceTraitant(),
            responsable,
            existant.createur(),
            classification,
            command.referenceExterne(),
            existant.dateCreation(),
            maintenant,
            existant.dateDernierChangementStatut(),
            existant.derniereRelanceAt(),
            visiteurExterne
        );
        CourrierModel saved = courrierRepo.update(maj);
        journalAudit.enregistrer(new JournalAuditModel(
            null,
            acteur.idUtilisateur(),
            "MODIFICATION_COURRIER",
            "COURRIER",
            saved.idCourrier(),
            "Modification du courrier " + saved.numeroChrono(),
            maintenant
        ));
        return saved;
    }
    private ClassificationNodeModel resoudreClassification(Long idClassification, SensCourrier sens, int annee) {
        if (idClassification != null) {
            ClassificationNodeModel node = classificationRepo.findById(idClassification)
                .orElseThrow(() -> new EntityNotFoundException("Nœud de classement introuvable"));
            if (Boolean.FALSE.equals(node.actif())) {
                throw new IllegalArgumentException("Le nœud de classement est inactif");
            }
            return node;
        }
        if (sens == null) return null;
        String codeSens;
        String prefixAnnee;
        switch (sens) {
            case SORTANT -> {
                codeSens = "COURRIERS_SORTANTS";
                prefixAnnee = "SORTANTS_";
            }
            case INTERNE -> {
                codeSens = "INTERNES";
                prefixAnnee = "INTERNES_";
            }
            default -> {
                codeSens = "COURRIERS_ENTRANTS";
                prefixAnnee = "ENTRANTS_";
            }
        }
        List<ClassificationNodeModel> noeuds = classificationRepo.tous();
        ClassificationNodeModel noeudSens = noeuds.stream()
            .filter(n -> !Boolean.FALSE.equals(n.actif()) && codeSens.equals(n.code()))
            .findFirst()
            .orElse(null);
        if (noeudSens == null) return null;
        String codeAnnee = String.valueOf(annee);
        return noeuds.stream()
            .filter(n -> !Boolean.FALSE.equals(n.actif()))
            .filter(n -> Objects.equals(n.idParent(), noeudSens.id()))
            .filter(n -> codeAnnee.equals(n.code()) || (prefixAnnee + codeAnnee).equals(n.code()))
            .findFirst()
            .orElse(noeudSens);
    }
}
