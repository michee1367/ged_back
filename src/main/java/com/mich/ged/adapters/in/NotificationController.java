package com.mich.ged.adapters.in;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.NotificationModel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;

@Tag(name="notifications", description="Consulter et gerer les notifications")
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationPort notificationPort;
    private final UtilisateurRepositoryPort utilisateurRepo;

    public NotificationController(NotificationPort notificationPort,
                                  UtilisateurRepositoryPort utilisateurRepo) {
        this.notificationPort = notificationPort;
        this.utilisateurRepo = utilisateurRepo;
    }

    @Operation(summary="lister les notifications de l'utilisateur connecte")
    @GetMapping
    public ResponseEntity<PagedResult<NotificationModel>> lister(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(name="page", defaultValue="1") int page,
        @RequestParam(name="per_page", defaultValue="20") int perPage
    ) {
        Long idUtilisateur = currentUserId(userDetails);
        return ResponseEntity.ok(notificationPort.listerParUtilisateur(idUtilisateur, page, perPage));
    }

    @Operation(summary="compter les notifications non lues")
    @GetMapping("/non-lues/count")
    public ResponseEntity<CompteurNonLues> compterNonLues(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long idUtilisateur = currentUserId(userDetails);
        return ResponseEntity.ok(new CompteurNonLues(notificationPort.compterNonLues(idUtilisateur)));
    }

    @Operation(summary="marquer une notification comme lue")
    @PatchMapping("/{id}/lu")
    public ResponseEntity<NotificationModel> marquerLue(
        @PathVariable(name="id") Long idNotification,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long idUtilisateur = currentUserId(userDetails);
        return ResponseEntity.ok(notificationPort.marquerLue(idNotification, idUtilisateur));
    }

    @Operation(summary="marquer toutes les notifications comme lues")
    @PatchMapping("/tout-lu")
    public ResponseEntity<Void> marquerToutesLues(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long idUtilisateur = currentUserId(userDetails);
        notificationPort.marquerToutesLues(idUtilisateur);
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new EntityNotFoundException("Utilisateur non authentifie");
        }
        return utilisateurRepo.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur n'existe pas"))
            .idUtilisateur();
    }

    public record CompteurNonLues(long nonLues) {
    }
}
