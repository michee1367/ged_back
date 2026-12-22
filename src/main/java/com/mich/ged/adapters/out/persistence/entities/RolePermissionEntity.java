package com.mich.ged.adapters.out.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "role_permissions")
@IdClass(RolePermissionId.class)
public class RolePermissionEntity {

    @Id
    @Column(name = "role", nullable = false, length = 50)
    private String role;

    @Id
    @Column(name = "permission", nullable = false, length = 80)
    private String permission;

    public RolePermissionEntity() {}

    public RolePermissionEntity(String role, String permission) {
        this.role = role;
        this.permission = permission;
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
}
