package com.mich.ged.domain.dto;

import java.time.LocalDate;

import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.OrigineDocument;
import com.mich.ged.domain.models.StatutDocumentaire;

public record DocumentQuery(
    String q,
    OrigineDocument origine,
    StatutDocumentaire statut,
    Confidentialite confidentialite,
    Long idClassification,
    Long idServiceProprietaire,
    Long idCourrier,
    Boolean racineClassification,
    LocalDate dateDebut,
    LocalDate dateFin,
    int page,
    int perPage
) {
}
