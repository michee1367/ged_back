package com.mich.ged.domain.models;

public record ClassificationNodeModel(
    Long id,
    Long idParent,
    String code,
    String libelle,
    TypeClassification type,
    Long idService,
    Integer ordre,
    Boolean actif
) {
}
