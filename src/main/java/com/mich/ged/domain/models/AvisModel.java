package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * AvisModel
 */
public record AvisModel(
    Long idAvis,
    CourrierModel courrier,
    UtilisateurModel demandeur,
    UtilisateurModel destinataire,
    String instruction,
    String reponse,
    LocalDateTime dateDemande,
    LocalDateTime dateReponse,
    String statut
) {
}
