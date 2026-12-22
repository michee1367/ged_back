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

import com.mich.ged.domain.dto.DocumentScope;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class DocumentSecurityService {

    private final UtilisateurRepositoryPort utilisateurRepo;
    private final ServiceRepositoryPort serviceRepo;
    private final CourrierSecurityService courrierSecurityService;

    public DocumentSecurityService(UtilisateurRepositoryPort utilisateurRepo,
                                   ServiceRepositoryPort serviceRepo,
                                   CourrierSecurityService courrierSecurityService) {
        this.utilisateurRepo = utilisateurRepo;
        this.serviceRepo = serviceRepo;
        this.courrierSecurityService = courrierSecurityService;
    }

    public void verifierAccesDocument(DocumentModel document, String nomUtilisateur) {
        if (document == null) throw new EntityNotFoundException("Document introuvable");
        if (document.idCourrier() != null) {
            courrierSecurityService.verifierAccesLecture(document.idCourrier(), nomUtilisateur);
            return;
        }
        UtilisateurModel acteur = chargerActeur(nomUtilisateur);
        if (estAdministrateur(acteur) || aAccesTotal(acteur)) return;
        if (acteur.service() == null || document.serviceProprietaire() == null) throw new SecurityException("Accès non autorisé au document.");
        Long serviceActeur = acteur.service().idService();
        Long serviceDoc = document.serviceProprietaire().idService();
        boolean chef = acteur.roles() != null && (acteur.roles().contains(TypeRole.DIRECTEUR) || acteur.roles().contains(TypeRole.CHEF_DIVISION) || acteur.roles().contains(TypeRole.CHEF_BUREAU));
        if (!chef) {
            if (Objects.equals(serviceActeur, serviceDoc)) return;
            throw new SecurityException("Accès non autorisé au document.");
        }
        // chef: autoriser sous-arbre
        if (perimetreLecture(nomUtilisateur).serviceIds() != null && perimetreLecture(nomUtilisateur).serviceIds().contains(serviceDoc)) return;
        throw new SecurityException("Accès non autorisé au document.");
    }

    public DocumentScope perimetreLecture(String nomUtilisateur) {
        UtilisateurModel acteur = chargerActeur(nomUtilisateur);

        if (estAdministrateur(acteur) || aAccesTotal(acteur)) {
            return DocumentScope.globalScope();
        }
        if (estVisiteur(acteur)) {
            return DocumentScope.vide();
        }
        if (acteur.service() == null) {
            return DocumentScope.vide();
        }

        Long idServiceActeur = acteur.service().idService();
        boolean accesSousArbre = acteur.roles() != null && (
            acteur.roles().contains(TypeRole.DIRECTEUR) ||
            acteur.roles().contains(TypeRole.CHEF_DIVISION) ||
            acteur.roles().contains(TypeRole.CHEF_BUREAU)
        );

        if (!accesSousArbre) {
            return DocumentScope.services(Set.of(idServiceActeur));
        }

        Map<Long, List<Long>> enfants = new HashMap<>();
        for (ServiceModel service : serviceRepo.tous()) {
            if (service.idParent() != null) {
                enfants.computeIfAbsent(service.idParent(), k -> new ArrayList<>())
                    .add(service.idService());
            }
        }

        Set<Long> visibles = new HashSet<>();
        Deque<Long> pile = new ArrayDeque<>();
        pile.push(idServiceActeur);
        while (!pile.isEmpty()) {
            Long courant = pile.pop();
            if (!visibles.add(courant)) {
                continue;
            }
            for (Long enfant : enfants.getOrDefault(courant, List.of())) {
                pile.push(enfant);
            }
        }
        return DocumentScope.services(visibles);
    }

    public UtilisateurModel chargerActeur(String nomUtilisateur) {
        return utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));
    }

    public void verifierLectureDocument(DocumentModel document, String nomUtilisateur) {
        if (document == null) {
            throw new EntityNotFoundException("Document introuvable");
        }
        if (document.idCourrier() != null) {
            courrierSecurityService.verifierAccesLecture(document.idCourrier(), nomUtilisateur);
            return;
        }
        UtilisateurModel acteur = chargerActeur(nomUtilisateur);
        if (estAdministrateur(acteur) || aAccesTotal(acteur)) {
            return;
        }
        if (estVisiteur(acteur)) {
            throw new SecurityException("Un compte visiteur ne peut consulter que les documents liés à ses courriers.");
        }
        DocumentScope scope = perimetreLecture(nomUtilisateur);
        boolean auteur = document.auteur() != null
            && Objects.equals(document.auteur().idUtilisateur(), acteur.idUtilisateur());
        boolean portee = porteeAutorisee(document, scope);
        if (auteur || (portee && confidentialiteAutorisee(document, scope))) {
            return;
        }
        throw new SecurityException("Accès non autorisé à ce document.");
    }

    public UtilisateurModel verifierEcriture(String nomUtilisateur) {
        UtilisateurModel acteur = chargerActeur(nomUtilisateur);
        if (estAdministrateur(acteur) || aAccesTotal(acteur)) {
            throw new SecurityException("Ce profil dispose d'un accès en lecture seule sur la GED.");
        }
        if (estVisiteur(acteur)) {
            throw new SecurityException("Un compte visiteur ne peut pas modifier la GED.");
        }
        return acteur;
    }

    public void verifierEcritureDocument(DocumentModel document, String nomUtilisateur) {
        if (document != null && document.idCourrier() != null) {
            courrierSecurityService.verifierAccesEcriture(document.idCourrier(), nomUtilisateur);
            return;
        }
        UtilisateurModel acteur = verifierEcriture(nomUtilisateur);
        if (document.auteur() != null && Objects.equals(document.auteur().idUtilisateur(), acteur.idUtilisateur())) {
            return;
        }
        DocumentScope scope = perimetreLecture(nomUtilisateur);
        if (porteeAutorisee(document, scope) && confidentialiteAutorisee(document, scope)) {
            return;
        }
        throw new SecurityException("Vous n'avez pas les droits d'écriture sur ce document.");
    }

    private boolean porteeAutorisee(DocumentModel document, DocumentScope scope) {
        if (scope.global()) {
            return true;
        }
        if (document.serviceProprietaire() != null
                && scope.serviceIds().contains(document.serviceProprietaire().idService())) {
            return true;
        }
        return document.classification() != null
            && document.classification().idService() != null
            && scope.serviceIds().contains(document.classification().idService());
    }

    private boolean confidentialiteAutorisee(DocumentModel document, DocumentScope scope) {
        return scope.confidentialiteAutorisee(document.confidentialite());
    }

    private boolean aAccesTotal(UtilisateurModel acteur) {
        if (acteur.roles() == null) return false;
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
}
