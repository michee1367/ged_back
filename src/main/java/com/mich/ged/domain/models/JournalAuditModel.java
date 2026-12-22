package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * JournalAuditModel
 */
public record JournalAuditModel(
    Long idJournal,
    Long idUtilisateur,
    String action,
    String entite,
    Long idEntite,
    String details,
    LocalDateTime dateAction
) {
}
