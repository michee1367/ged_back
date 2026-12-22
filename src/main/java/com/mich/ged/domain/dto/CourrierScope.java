package com.mich.ged.domain.dto;

import java.util.Set;

/**
 * Périmètre de lecture des courriers pour un utilisateur.
 * <ul>
 *   <li>{@code global=true} : accès à tous les courriers (haute hiérarchie, administrateur).</li>
 *   <li>{@code serviceIds} : services visibles (service seul ou sous-arbre).</li>
 *   <li>{@code idVisiteurExterne} : compte visiteur, restreint à ses courriers entrants non confidentiels.</li>
 *   <li>{@code idAvisDestinataireDemande} : inclut aussi les courriers où cet utilisateur a un avis en attente (DEMANDE).</li>
 * </ul>
 */
public record CourrierScope(boolean global, Set<Long> serviceIds, Long idVisiteurExterne, Long idAvisDestinataireDemande, Long idServiceActeur) {

    public CourrierScope {
        serviceIds = serviceIds == null ? Set.of() : Set.copyOf(serviceIds);
    }

    public static CourrierScope globalScope() {
        return new CourrierScope(true, Set.of(), null, null, null);
    }

    public static CourrierScope vide() {
        return new CourrierScope(false, Set.of(), null, null, null);
    }

    public static CourrierScope visiteur(Long idVisiteurExterne) {
        return new CourrierScope(false, Set.of(), idVisiteurExterne, null, null);
    }

    public static CourrierScope services(Set<Long> serviceIds) {
        return new CourrierScope(false, serviceIds, null, null, null);
    }

    public static CourrierScope servicesEtAvis(Set<Long> serviceIds, Long idAvisDestinataireDemande) {
        return new CourrierScope(false, serviceIds, null, idAvisDestinataireDemande, null);
    }

    public static CourrierScope servicesAvisEtActeur(Set<Long> serviceIds, Long idAvisDestinataireDemande, Long idServiceActeur) {
        return new CourrierScope(false, serviceIds, null, idAvisDestinataireDemande, idServiceActeur);
    }

    public boolean estVide() {
        return !global && serviceIds.isEmpty() && idVisiteurExterne == null && idAvisDestinataireDemande == null && idServiceActeur == null;
    }
}
