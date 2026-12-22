package com.mich.ged.application;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.out.RolePermissionRepositoryPort;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.security.Permission;

@Service
public class RolePermissionService {

    private static final Set<Permission> ECRITURES_METIER = EnumSet.of(
        Permission.COURRIER_CREER,
        Permission.COURRIER_VALIDER,
        Permission.COURRIER_REJETER,
        Permission.COURRIER_TRAITER,
        Permission.COURRIER_ENVOYER,
        Permission.COURRIER_CLOTURER,
        Permission.COURRIER_GENERER_SORTANT,
        Permission.AVIS_DEMANDER,
        Permission.AVIS_REPONDRE,
        Permission.VISA_DEMANDER,
        Permission.VISA_SIGNER,
        Permission.PROJET_REDIGER,
        Permission.PROJET_VALIDER,
        Permission.DOCUMENT_AJOUTER,
        Permission.DOCUMENT_MODIFIER,
        Permission.DOCUMENT_VERSER,
        Permission.DOCUMENT_ARCHIVER,
        Permission.CLASSIFICATION_GERER,
        Permission.AR_GENERER,
        Permission.AR_MARQUER_ENVOYE
    );

    private static final Set<Permission> ADMIN_CRITIQUES = EnumSet.of(
        Permission.UTILISATEUR_GERER,
        Permission.REFERENTIEL_GERER
    );

    private final RolePermissionRepositoryPort repo;
    private final Map<TypeRole, Set<Permission>> cache = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;

    public RolePermissionService(RolePermissionRepositoryPort repo) {
        this.repo = repo;
    }

    public synchronized void recharger() {
        Map<TypeRole, Set<Permission>> all = repo.findAll();
        cache.clear();
        for (TypeRole r : TypeRole.values()) {
            Set<Permission> p = all.getOrDefault(r, Set.of());
            cache.put(r, p.isEmpty() ? EnumSet.noneOf(Permission.class) : EnumSet.copyOf(p));
        }
        loaded = true;
    }

    private void ensureLoaded() {
        if (!loaded) recharger();
    }

    public Set<Permission> pour(Set<TypeRole> roles) {
        ensureLoaded();
        if (roles == null || roles.isEmpty()) return EnumSet.noneOf(Permission.class);
        Set<Permission> permissions = EnumSet.noneOf(Permission.class);
        for (TypeRole role : roles) {
            permissions.addAll(cache.getOrDefault(role, Set.of()));
        }
        if (roles.contains(TypeRole.ADMINISTRATEUR)) {
            permissions.removeAll(ECRITURES_METIER);
        }
        return permissions;
    }

    public Set<String> autorites(Set<TypeRole> roles) {
        Set<String> autorites = new HashSet<>();
        for (Permission permission : pour(roles)) autorites.add("PERM_" + permission.name());
        return autorites;
    }

    public Map<TypeRole, Set<Permission>> matrice() {
        ensureLoaded();
        Map<TypeRole, Set<Permission>> out = new java.util.EnumMap<>(TypeRole.class);
        for (TypeRole r : TypeRole.values()) {
            Set<Permission> p = cache.getOrDefault(r, Set.of());
            out.put(r, p.isEmpty() ? EnumSet.noneOf(Permission.class) : EnumSet.copyOf(p));
        }
        return out;
    }

    @Transactional
    public void mettreAJourRole(TypeRole role, Set<Permission> permissions) {
        if (role == null) throw new IllegalArgumentException("Rôle requis");
        Set<Permission> safe = (permissions == null || permissions.isEmpty()) ? EnumSet.noneOf(Permission.class) : EnumSet.copyOf(permissions);
        if (role == TypeRole.ADMINISTRATEUR && !safe.containsAll(ADMIN_CRITIQUES)) {
            throw new IllegalArgumentException("L'administrateur doit conserver les permissions UTILISATEUR_GERER et REFERENTIEL_GERER.");
        }
        repo.replaceRolePermissions(role, safe);
        recharger();
    }
}
