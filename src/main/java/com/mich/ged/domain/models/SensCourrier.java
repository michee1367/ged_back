package com.mich.ged.domain.models;

/**
 * SensCourrier
 */
public enum SensCourrier {
    ENTRANT, SORTANT, INTERNE;

    public String prefixeChrono() {
        return switch (this) {
            case ENTRANT -> "CE";
            case SORTANT -> "CS";
            case INTERNE -> "CI";
        };
    }
}
