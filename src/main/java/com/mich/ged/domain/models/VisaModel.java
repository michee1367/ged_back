package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * VisaModel
 */
public record VisaModel(
    Long idVisa,
    CourrierModel courrier,
    UtilisateurModel signataire,
    Integer ordre,
    String statut,
    String commentaire,
    LocalDateTime dateVisa
) {
}
