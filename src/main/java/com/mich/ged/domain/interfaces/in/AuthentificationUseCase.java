package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.UtilisateurModel;

public interface AuthentificationUseCase {
    ConnexionReponse seConnecter(ConnexionCommand command);

    UtilisateurModel profil(String username);

    /**
     * ConnexionCommand
     */
    public record ConnexionCommand(
        String username,
        String password
    ) {

    }

    /**
     * ConnexionReponse
     */
    public record ConnexionReponse(
        String accessToken,
        String type
    ) {
    }
}
