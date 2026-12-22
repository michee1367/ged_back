package com.mich.ged.adapters.in;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererUtilisateursUseCase;
import com.mich.ged.domain.interfaces.in.GererUtilisateursUseCase.CreerUtilisateurCommand;
import com.mich.ged.domain.interfaces.in.GererUtilisateursUseCase.ModifierUtilisateurCommand;
import com.mich.ged.domain.models.UtilisateurBrefModel;
import com.mich.ged.domain.models.UtilisateurModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * UtilisateurController
 */
@RestController
@RequestMapping("/utilisateurs")
@Tag(name="utilisateurs", description="gerer les utilsateurs")
public class UtilisateurController {

    private GererUtilisateursUseCase gererUtilisateursUseCase;

    public UtilisateurController(
        GererUtilisateursUseCase gererUtilisateursUseCase
    ) {
        this.gererUtilisateursUseCase = gererUtilisateursUseCase;
    }

    @Operation(summary="fourni les utilisateurs")
    //@SecurityRequirement(name="jwt")
    //@Parameter(name="Authorization", in = ParameterIn.HEADER, required=true)
    @GetMapping()
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_LIRE')")
    public ResponseEntity<PagedResult<UtilisateurModel>> donnerListeUtilisateurs(
        @RequestParam(name="page", defaultValue="1") int page,
        @RequestParam(name="per_page", defaultValue="10") int perPage
    ) {
        PagedResult<UtilisateurModel> result = gererUtilisateursUseCase.lister(page, perPage);

        return ResponseEntity.ok(result);
    }

    @Operation(summary="fourni l'annuaire des utilisateurs (id + nom complet)")
    @GetMapping("/annuaire")
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_LIRE')")
    public ResponseEntity<List<UtilisateurBrefDto>> donnerAnnuaire() {
        List<UtilisateurBrefModel> result = gererUtilisateursUseCase.listerAnnuaire();

        return ResponseEntity.ok(
                result.stream()
                        .map(model -> new UtilisateurBrefDto(model.idUtilisateur(), model.nomComplet()))
                        .toList()
        );
    }

    @Operation(summary="fourni les comptes visiteurs actifs")
    @GetMapping("/visiteurs")
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_LIRE')")
    public ResponseEntity<List<UtilisateurBrefDto>> donnerVisiteurs() {
        List<UtilisateurBrefModel> result = gererUtilisateursUseCase.listerVisiteursActifs();

        return ResponseEntity.ok(
                result.stream()
                        .map(model -> new UtilisateurBrefDto(model.idUtilisateur(), model.nomComplet()))
                        .toList()
        );
    }

    @Operation(summary="profil de l'utilisateur connecte")
    @GetMapping("/me")
    public ResponseEntity<UtilisateurModel> me(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(gererUtilisateursUseCase.monProfil(principal.getUsername()));
    }

    @Operation(summary="modifie le profil de l'utilisateur connecte")
    @PutMapping("/me")
    public ResponseEntity<UtilisateurModel> modifierMonProfil(
        @AuthenticationPrincipal UserDetails principal,
        @RequestBody GererUtilisateursUseCase.ModifierProfilCommand command
    ) {
        return ResponseEntity.ok(gererUtilisateursUseCase.modifierMonProfil(principal.getUsername(), command));
    }

    @Operation(summary="enregistre les utilisateurs")
    @Parameter(name="Authorization", in = ParameterIn.HEADER, required=true)
    @PostMapping()
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_GERER')")
    public ResponseEntity<UtilisateurModel> enregistrer(
        @RequestBody CreerUtilisateurCommand command  
    ) {

        UtilisateurModel model = gererUtilisateursUseCase.creerUtilisateur(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(model);

        //throw new UnsupportedOperationException("Method non implementée");
    }

    @Operation(summary="modifie les données d'un utilisateur")
    @Parameter(name="Authorization", in = ParameterIn.HEADER, required=true)
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_GERER')")
    public ResponseEntity<UtilisateurModel> modifier(
        @PathVariable(name="id") Long idUtilisateur,
        @RequestBody ModifierUtilisateurCommand command  
    ) {

        UtilisateurModel model = gererUtilisateursUseCase.modifier(idUtilisateur, command);
        return ResponseEntity.ok(model);
    }

    @Operation(summary="active/désactive un utilisateur")
    @Parameter(name="Authorization", in = ParameterIn.HEADER, required=true)
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAuthority('PERM_UTILISATEUR_GERER')")
    public ResponseEntity<UtilisateurModel> modifierStatut(
        @PathVariable(name="id") Long idUtilisateur,
        @RequestBody ModifierStatutDto data
    ) {

        UtilisateurModel model = gererUtilisateursUseCase.modifierStatut(idUtilisateur, data.actif());
        return ResponseEntity.ok(model);
    }

    /* -------------------------------------------------------- */
    //
    // DTO
    //
    /* --------------------------------------------------------- */

    /**
     * Entree de l'annuaire : identifiant et nom complet uniquement.
     */
    public record UtilisateurBrefDto(
        Long idUtilisateur,
        String nomComplet
    ) {
    }

    public record ModifierStatutDto(
        boolean actif
    ) {
    }
     
    
}