package com.mich.ged.security;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.mich.ged.application.RolePermissionService;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

@Service
public class CustomUserDetailservice implements UserDetailsService {

    private final UtilisateurRepositoryPort utilisateurRepository;
    private final RolePermissionService rolePermissionService;

    public CustomUserDetailservice(
        UtilisateurRepositoryPort utilisateurRepository,
        RolePermissionService rolePermissionService
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.rolePermissionService = rolePermissionService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UtilisateurModel user = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé: " + username));
        
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (user.roles() == null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        } else {
            user.roles().stream()
                    .map((TypeRole role) -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                    .forEach(authorities::add);

            rolePermissionService.autorites(user.roles()).stream()
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        }

        boolean actif = user.actif() == null || user.actif();

        return new User(
                user.phoneNumber(),
                user.motDePasse(),
                actif,
                true,
                true,
                true,
                authorities
        );
        
    }
}
