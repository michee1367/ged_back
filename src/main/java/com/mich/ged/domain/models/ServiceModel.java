package com.mich.ged.domain.models;

/**
 * ServiceModel
 */
public record ServiceModel(
    Long idService,
    String nom,
    String code,
    TypeService typeService,
    Long idParent
) {
}
