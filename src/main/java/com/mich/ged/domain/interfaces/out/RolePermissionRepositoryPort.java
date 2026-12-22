package com.mich.ged.domain.interfaces.out;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.security.Permission;

public interface RolePermissionRepositoryPort {
    Map<TypeRole, Set<Permission>> findAll();
    Set<Permission> findByRole(TypeRole role);
    void replaceRolePermissions(TypeRole role, Set<Permission> permissions);
}
