package com.mich.ged.application;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.mich.ged.domain.dto.CourrierScope;
import com.mich.ged.domain.interfaces.out.AvisRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.interfaces.out.TransfertCourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.interfaces.out.VisaRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CourrierSecurityService {

    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final ServiceRepositoryPort serviceRepo;
    private final AvisRepositoryPort avisRepo;
    private final VisaRepositoryPort visaRepo;
    private final TransfertCourrierRepositoryPort transfertRepo;

    public CourrierSecurityService(CourrierRepositoryPort courrierRepo,
                                  UtilisateurRepositoryPort utilisateurRepo,
                                  ServiceRepositoryPort serviceRepo,
                                  AvisRepositoryPort avisRepo,
                                  VisaRepositoryPort visaRepo,
                                  TransfertCourrierRepositoryPort transfertRepo) {
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.serviceRepo = serviceRepo;
        this.avisRepo = avisRepo;
        this.visaRepo = visaRepo;
        this.transfertRepo = transfertRepo;
    }

    public UtilisateurModel verifierAccesLecture(Long idCourrier, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        if (estVisiteur(acteur)) {
            if (accesVisiteur(acteur, courrier)) return acteur;
            throw new SecurityException("Un compte visiteur ne peut consulter que les courriers dont il est le visiteur externe.");
        }

        boolean avisDemande = estAvisDemandeEnCours(acteur, courrier);
        boolean baseAcces = aAccesCourrierBase(acteur, courrier) || avisDemande;
        if (!baseAcces) {
            throw new SecurityException("Accès non autorisé à ce courrier.");
        }

        if (courrier.confidentialite() == Confidentialite.RESTREINT) {
            if (estResponsable(acteur, courrier) || (estChef(acteur) && aAccesService(acteur, courrier))) return acteur;
            throw new SecurityException("Courrier restreint: accès réservé au responsable et aux chefs.");
        }
        if (courrier.confidentialite() == Confidentialite.CONFIDENTIEL) {
            if (estResponsable(acteur, courrier) || (estChef(acteur) && aAccesService(acteur, courrier)) || avisDemande) return acteur;
            throw new SecurityException("Courrier confidentiel: accès non autorisé.");
        }
        return acteur;
    }

    public UtilisateurModel verifierAccesEcriture(Long idCourrier, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        if (acteur.roles() != null && (acteur.roles().contains(TypeRole.ADMINISTRATEUR) || acteur.roles().contains(TypeRole.MINISTRE) || acteur.roles().contains(TypeRole.CABINET) || acteur.roles().contains(TypeRole.SECRETAIRE_GENERAL))) {
            throw new SecurityException("Ce profil dispose d'un accès en lecture seule sur les courriers.");
        }

        transfertRepo.findActifByCourrier(idCourrier).ifPresent(t -> {
            if (acteur.service() == null || courrier.serviceTraitant() == null
                || !Objects.equals(acteur.service().idService(), courrier.serviceTraitant().idService())) {
                throw new SecurityException("Courrier en cours de transfert (" + t.statut() + ") : seul le service cible peut encore le modifier.");
            }
        });

        if (estResponsable(acteur, courrier) || estSecretaire(acteur, courrier) || estChef(acteur) && aAccesService(acteur, courrier)) {
            verifierAccesLecture(idCourrier, nomUtilisateur);
            return acteur;
        }

        throw new SecurityException("Vous n'avez pas les droits d'écriture sur ce courrier.");
    }

    public void verifierDroitAvis(Long idCourrier, String nomUtilisateur) {
        UtilisateurModel acteur = verifierAccesLecture(idCourrier, nomUtilisateur);
        // any authenticated reader with access can give avis (including read-only high profiles) per rules
    }

    public void verifierDroitActionTraitement(Long idCourrier, String nomUtilisateur) {
        verifierAccesEcriture(idCourrier, nomUtilisateur);
    }

    public boolean peutLire(CourrierModel courrier, String nomUtilisateur) {
        try {
            UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur).orElse(null);
            if (acteur == null) return false;
            if (estVisiteur(acteur)) return accesVisiteur(acteur, courrier);
            boolean avisDemande = estAvisDemandeEnCours(acteur, courrier);
            boolean baseAcces = aAccesCourrierBase(acteur, courrier) || avisDemande;
            if (!baseAcces) return false;
            if (courrier.confidentialite() == Confidentialite.RESTREINT) return estResponsable(acteur, courrier) || (estChef(acteur) && aAccesService(acteur, courrier));
            if (courrier.confidentialite() == Confidentialite.CONFIDENTIEL) return estResponsable(acteur, courrier) || (estChef(acteur) && aAccesService(acteur, courrier)) || avisDemande;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean peutLireCourrier(Long idCourrier, String nomUtilisateur) {
        return courrierRepo.findById(idCourrier).map(c -> peutLire(c, nomUtilisateur)).orElse(false);
    }

    /**
     * Calcule le périmètre de visibilité des listes de courriers pour un utilisateur.
     * Par défaut: service de l'utilisateur uniquement (+ courriers avec avis DEMANDE le concernant).
     */
    public CourrierScope perimetreLecture(String nomUtilisateur) {
        return perimetreLecture(nomUtilisateur, false);
    }

    public CourrierScope perimetreLecture(String nomUtilisateur, boolean inclureSousServices) {
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        if (estVisiteur(acteur)) {
            return CourrierScope.visiteur(acteur.idUtilisateur());
        }

        if (aAcccesTotal(acteur)) {
            return CourrierScope.globalScope();
        }

        if (acteur.service() == null || acteur.service().idService() == null) {
            return CourrierScope.servicesAvisEtActeur(Set.of(), acteur.idUtilisateur(), null);
        }

        Long idServiceActeur = acteur.service().idService();
        Set<Long> serviceIds = (inclureSousServices && estChef(acteur))
            ? idsServiceEtDescendants(idServiceActeur)
            : Set.of(idServiceActeur);
        return CourrierScope.servicesAvisEtActeur(serviceIds, acteur.idUtilisateur(), idServiceActeur);
    }

    private boolean aAcccesTotal(UtilisateurModel acteur) {
        if (acteur.roles() == null) return false;
        // Haute hiérarchie transverse
        return acteur.roles().contains(TypeRole.MINISTRE) ||
               acteur.roles().contains(TypeRole.CABINET) ||
               acteur.roles().contains(TypeRole.SECRETAIRE_GENERAL);
    }

    private boolean estAdministrateur(UtilisateurModel acteur) {
        return acteur.roles() != null && acteur.roles().contains(TypeRole.ADMINISTRATEUR);
    }

    private boolean estVisiteur(UtilisateurModel acteur) {
        return acteur.roles() != null && acteur.roles().contains(TypeRole.VISIT);
    }

    private boolean accesVisiteur(UtilisateurModel acteur, CourrierModel courrier) {
        if (courrier.sens() != SensCourrier.ENTRANT || courrier.visiteurExterne() == null) {
            return false;
        }
        if (courrier.confidentialite() != Confidentialite.PUBLIC
                && courrier.confidentialite() != Confidentialite.INTERNE) {
            return false;
        }
        return Objects.equals(courrier.visiteurExterne().idUtilisateur(), acteur.idUtilisateur());
    }

    private boolean aAccesService(UtilisateurModel acteur, CourrierModel courrier) {
        if (acteur.service() == null || courrier.serviceTraitant() == null) return false;

        Long idServiceActeur = acteur.service().idService();
        Long idServiceCourant = courrier.serviceTraitant().idService();
        boolean accesSousArbre = acteur.roles() != null && (
            acteur.roles().contains(TypeRole.DIRECTEUR) ||
            acteur.roles().contains(TypeRole.CHEF_DIVISION) ||
            acteur.roles().contains(TypeRole.CHEF_BUREAU)
        );

        if (!accesSousArbre) {
            return Objects.equals(idServiceActeur, idServiceCourant);
        }

        // Un responsable accède à son service et à tous ses services descendants :
        // on remonte la chaîne parentale depuis le service traitant.
        Set<Long> vus = new HashSet<>();
        while (idServiceCourant != null && vus.add(idServiceCourant)) {
            if (Objects.equals(idServiceActeur, idServiceCourant)) {
                return true;
            }
            idServiceCourant = serviceRepo.findById(idServiceCourant)
                .map(ServiceModel::idParent)
                .orElse(null);
        }

        return false;
    }

    private boolean estImplique(UtilisateurModel acteur, CourrierModel courrier) {
        boolean avisConcerne = avisRepo.findByCourrier(courrier.idCourrier()).stream()
            .anyMatch(a -> a.destinataire() != null && Objects.equals(a.destinataire().idUtilisateur(), acteur.idUtilisateur()));
        boolean visaConcerne = visaRepo.findByCourrier(courrier.idCourrier()).stream()
            .anyMatch(v -> v.signataire() != null && Objects.equals(v.signataire().idUtilisateur(), acteur.idUtilisateur()));
        return avisConcerne || visaConcerne;
    }

    private boolean estResponsable(UtilisateurModel acteur, CourrierModel courrier) {
        return courrier.agentResponsable() != null && acteur.idUtilisateur() != null
            && Objects.equals(courrier.agentResponsable().idUtilisateur(), acteur.idUtilisateur());
    }
    private boolean estSecretaire(UtilisateurModel acteur, CourrierModel courrier) {
        return courrier.serviceTraitant() != null && acteur.service() != null && acteur.roles() != null
            && Objects.equals(courrier.serviceTraitant().idService(), acteur.service().idService())
            && acteur.roles().contains(TypeRole.SECRETAIRE_BUREAU);
    }

    private boolean estCreateur(UtilisateurModel acteur, CourrierModel courrier) {
        return courrier.createur() != null && acteur.idUtilisateur() != null
            && Objects.equals(courrier.createur().idUtilisateur(), acteur.idUtilisateur());
    }

    private boolean estChef(UtilisateurModel acteur) {
        return acteur.roles() != null && (acteur.roles().contains(TypeRole.DIRECTEUR) || acteur.roles().contains(TypeRole.CHEF_DIVISION) || acteur.roles().contains(TypeRole.CHEF_BUREAU));
    }

    private boolean estHauteHierarchie(UtilisateurModel acteur) {
        return aAcccesTotal(acteur);
    }

    private boolean estAvisDemandeEnCours(UtilisateurModel acteur, CourrierModel courrier) {
        return avisRepo.findByCourrier(courrier.idCourrier()).stream()
            .anyMatch(a -> a.destinataire() != null && Objects.equals(a.destinataire().idUtilisateur(), acteur.idUtilisateur())
                && "DEMANDE".equals(a.statut()));
    }

    private boolean aAccesCourrierBase(UtilisateurModel acteur, CourrierModel courrier) {
        if (aAcccesTotal(acteur)) {
            return true;
        }
        if (acteur.service() != null && courrier.serviceTraitant() != null
                && Objects.equals(acteur.service().idService(), courrier.serviceTraitant().idService())) {
            return true;
        }
        // Le service créateur conserve la visibilité (lecture) même après transfert.
        if (acteur.service() != null && courrier.createur() != null && courrier.createur().service() != null
                && Objects.equals(acteur.service().idService(), courrier.createur().service().idService())) {
            return true;
        }
        // Tout service ayant transféré le courrier (source d'un transfert) conserve la visibilité (lecture).
        if (acteur.service() != null) {
            boolean sourceTransfert = transfertRepo.findByCourrier(courrier.idCourrier()).stream()
                .anyMatch(t -> t.serviceSource() != null && Objects.equals(t.serviceSource().idService(), acteur.service().idService()));
            if (sourceTransfert) return true;
        }
        return estChef(acteur) && aAccesService(acteur, courrier);
    }

    private Set<Long> idsServiceEtDescendants(Long rootId) {
        Map<Long, List<Long>> enfants = new HashMap<>();
        for (ServiceModel service : serviceRepo.tous()) {
            if (service.idParent() != null) {
                enfants.computeIfAbsent(service.idParent(), k -> new ArrayList<>()).add(service.idService());
            }
        }
        Set<Long> visibles = new HashSet<>();
        Deque<Long> pile = new ArrayDeque<>();
        pile.push(rootId);
        while (!pile.isEmpty()) {
            Long courant = pile.pop();
            if (!visibles.add(courant)) continue;
            for (Long enfant : enfants.getOrDefault(courant, List.of())) pile.push(enfant);
        }
        return visibles;
    }
}
