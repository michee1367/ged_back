package com.mich.ged.adapters.in;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.application.RolePermissionService;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.security.Permission;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/admin/permissions")
public class AdminPermissionController {

    private final RolePermissionService rolePermissionService;

    public AdminPermissionController(RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    public record RolePermissionsDto(@NotNull TypeRole role, @NotNull Set<Permission> permissions) {}
    public record MatriceDto(List<TypeRole> roles, List<Permission> permissions, List<RolePermissionsDto> matrice) {}

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public MatriceDto matrice() {
        Map<TypeRole, Set<Permission>> matrice = rolePermissionService.matrice();
        List<RolePermissionsDto> rows = Arrays.stream(TypeRole.values())
            .map(r -> new RolePermissionsDto(r, matrice.getOrDefault(r, EnumSet.noneOf(Permission.class))))
            .toList();
        return new MatriceDto(List.of(TypeRole.values()), List.of(Permission.values()), rows);
    }

    @PutMapping("/{role}")
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public RolePermissionsDto mettreAJour(@PathVariable TypeRole role, @Valid @RequestBody UpdateRequest body) {
        rolePermissionService.mettreAJourRole(role, body.permissions());
        return new RolePermissionsDto(role, rolePermissionService.matrice().getOrDefault(role, EnumSet.noneOf(Permission.class)));
    }

    public record UpdateRequest(@NotNull Set<Permission> permissions) {}
}
