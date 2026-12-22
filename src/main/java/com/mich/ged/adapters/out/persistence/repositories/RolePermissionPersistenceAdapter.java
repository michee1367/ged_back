package com.mich.ged.adapters.out.persistence.repositories;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.RolePermissionEntity;
import com.mich.ged.domain.interfaces.out.RolePermissionRepositoryPort;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.security.Permission;

@Component
public class RolePermissionPersistenceAdapter implements RolePermissionRepositoryPort {

    private final SpringDataRolePermissionRepository repo;

    public RolePermissionPersistenceAdapter(SpringDataRolePermissionRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<TypeRole, Set<Permission>> findAll() {
        Map<TypeRole, Set<Permission>> map = new EnumMap<>(TypeRole.class);
        for (TypeRole r : TypeRole.values()) map.put(r, EnumSet.noneOf(Permission.class));
        for (RolePermissionEntity e : repo.findAll()) {
            try {
                TypeRole role = TypeRole.valueOf(e.getRole());
                Permission perm = Permission.valueOf(e.getPermission());
                map.computeIfAbsent(role, k -> EnumSet.noneOf(Permission.class)).add(perm);
            } catch (IllegalArgumentException ignored) {
                // ignore unknown rows
            }
        }
        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Permission> findByRole(TypeRole role) {
        Set<Permission> set = EnumSet.noneOf(Permission.class);
        for (RolePermissionEntity e : repo.findByRole(role.name())) {
            try { set.add(Permission.valueOf(e.getPermission())); } catch (IllegalArgumentException ignored) {}
        }
        return set;
    }

    @Override
    @Transactional
    public void replaceRolePermissions(TypeRole role, Set<Permission> permissions) {
        repo.deleteByRole(role.name());
        if (permissions == null || permissions.isEmpty()) return;
        List<RolePermissionEntity> rows = permissions.stream()
            .map(p -> new RolePermissionEntity(role.name(), p.name()))
            .toList();
        repo.saveAll(rows);
    }
}
