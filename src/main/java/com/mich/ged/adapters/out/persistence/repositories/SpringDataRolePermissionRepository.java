package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mich.ged.adapters.out.persistence.entities.RolePermissionEntity;
import com.mich.ged.adapters.out.persistence.entities.RolePermissionId;

public interface SpringDataRolePermissionRepository extends JpaRepository<RolePermissionEntity, RolePermissionId> {
    List<RolePermissionEntity> findByRole(String role);
    void deleteByRole(String role);
}
