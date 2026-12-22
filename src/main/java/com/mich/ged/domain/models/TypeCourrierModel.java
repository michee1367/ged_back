package com.mich.ged.domain.models;

/**
 * TypeCourrierModel
 */
public record TypeCourrierModel(
    Long idTypeCourrier,
    String libelle,
    String code,
    SensCourrier sens,
    Integer delaiTraitementJours,
    Boolean actif
) {
    public boolean estActif() {
        return Boolean.TRUE.equals(actif);
    }
}
