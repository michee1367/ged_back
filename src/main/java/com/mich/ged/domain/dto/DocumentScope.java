package com.mich.ged.domain.dto;

import java.util.Set;

import com.mich.ged.domain.models.Confidentialite;

public record DocumentScope(boolean global, Set<Long> serviceIds, Long idAuteur,
                            Set<Confidentialite> confidentialites) {

    public DocumentScope {
        serviceIds = serviceIds == null ? Set.of() : Set.copyOf(serviceIds);
        confidentialites = confidentialites == null ? Set.of() : Set.copyOf(confidentialites);
    }

    public static DocumentScope globalScope() {
        return new DocumentScope(true, Set.of(), null, Set.of());
    }

    public static DocumentScope vide() {
        return new DocumentScope(false, Set.of(), null, Set.of());
    }

    public static DocumentScope services(Set<Long> serviceIds) {
        return new DocumentScope(false, serviceIds, null,
            Set.of(Confidentialite.PUBLIC, Confidentialite.INTERNE, Confidentialite.RESTREINT));
    }

    public static DocumentScope auteur(Long idAuteur) {
        return new DocumentScope(false, Set.of(), idAuteur, Set.of());
    }

    public boolean estVide() {
        return !global && serviceIds.isEmpty() && idAuteur == null;
    }

    public boolean confidentialiteAutorisee(Confidentialite confidentialite) {
        return global || confidentialites.isEmpty() || confidentialite == null
            || confidentialites.contains(confidentialite);
    }
}
