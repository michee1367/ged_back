package com.mich.ged.domain.interfaces.in;

import java.util.List;
import java.util.Set;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurBrefModel;
import com.mich.ged.domain.models.UtilisateurModel;

public interface GererUtilisateursUseCase {

    UtilisateurModel creerUtilisateur(CreerUtilisateurCommand command);
    UtilisateurModel modifier(Long idUtilisateur, ModifierUtilisateurCommand command);
    UtilisateurModel modifierStatut(Long idUtilisateur, boolean actif);
    
    PagedResult<UtilisateurModel> listerParService(Long idService);
    PagedResult<UtilisateurModel> lister(int page, int perPage);

    /**
     * Annuaire : liste non paginée des utilisateurs actifs, réduite à l'id
     * et au nom complet.
     */
    List<UtilisateurBrefModel> listerAnnuaire();

    /**
     * Comptes visiteurs actifs pouvant être associés à un courrier entrant.
     */
    List<UtilisateurBrefModel> listerVisiteursActifs();

    UtilisateurModel monProfil(String nomUtilisateur);
    UtilisateurModel modifierMonProfil(String nomUtilisateur, ModifierProfilCommand command);

    /**
     * CreerUtilisateurCommand
     */
    public record CreerUtilisateurCommand(
        Long idUtilisateur,
        String nom,
        String postNom,
        String prenom,
        String phoneNumber,
        String email,
        String motDePasse,
        Set<TypeRole> roles,
        Long idService,
        Boolean actif
    ) {
        
    }

    /**
     * ModifierUtilisateurCommand
     */
    public record ModifierUtilisateurCommand(
        String nom,
        String postNom,
        String prenom,
        String phoneNumber,
        String email,
        String motDePasse,
        Set<TypeRole> roles,
        Boolean actif,
        Long idService
    ) {
        
    }

    public record ModifierProfilCommand(
        String nom,
        String postNom,
        String prenom,
        String phoneNumber,
        String email,
        String motDePasse
    ) {
    }
    
}
