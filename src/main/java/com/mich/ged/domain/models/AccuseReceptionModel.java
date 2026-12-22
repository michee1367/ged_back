package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * AccuseReceptionModel
 */
public record AccuseReceptionModel(
    Long idAccuse,
    CourrierModel courrier,
    String numero,
    LocalDateTime dateGeneration,
    UtilisateurModel generePar,
    String destinataireExterne,
    Boolean envoye
) {
}
