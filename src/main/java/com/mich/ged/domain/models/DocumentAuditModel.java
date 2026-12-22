package com.mich.ged.domain.models;

import java.time.LocalDateTime;

public record DocumentAuditModel(
    Long id,
    Long idDocument,
    UtilisateurModel acteur,
    String action,
    String detail,
    LocalDateTime dateAction
) {
}
