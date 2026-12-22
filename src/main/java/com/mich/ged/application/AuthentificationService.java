package com.mich.ged.application;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.mich.ged.domain.interfaces.in.AuthentificationUseCase;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.UtilisateurModel;
import com.mich.ged.security.JwtUtils;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AuthentificationService implements AuthentificationUseCase {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UtilisateurRepositoryPort utilisateurRepo;

    public AuthentificationService(
        AuthenticationManager authenticationManager,
        JwtUtils jwtUtils,
        UtilisateurRepositoryPort utilisateurRepo
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.utilisateurRepo = utilisateurRepo;
    }

    @Override
    public ConnexionReponse seConnecter(ConnexionCommand command) {
        var authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(command.username(), command.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Long idUtilisateur = utilisateurRepo.findByUsername(userDetails.getUsername())
                .map(UtilisateurModel::idUtilisateur)
                .orElse(null);

        String token = jwtUtils.generateToken(userDetails, idUtilisateur);

        return new ConnexionReponse(token, "Bearer");
    }

    @Override
    public UtilisateurModel profil(String username) {
        return utilisateurRepo.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur n'existe pas"));
    }
}
