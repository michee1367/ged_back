package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * Relation entre deux courriers (ex: un sortant répond à un entrant).
 */
public record CourrierRelationModel(
    Long idRelation,
    Long idCourrierSource,
    Long idCourrierCible,
    TypeRelationCourrier typeRelation,
    Long idUtilisateur,
    LocalDateTime dateCreation
) {
}
