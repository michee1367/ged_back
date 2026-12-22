package com.mich.ged.domain.models;
import java.time.LocalDateTime;

public record NotificationModel(
    Long idNotification,
    UtilisateurModel utilisateur,
    ServiceModel service,
    String message,
    LocalDateTime dateEnvoi,
    Boolean lue,
    String type,
    String referenceType,
    Long referenceId
) {
    public NotificationModel(Long idNotification, UtilisateurModel utilisateur, ServiceModel service, String message, LocalDateTime dateEnvoi, Boolean lue) {
        this(idNotification, utilisateur, service, message, dateEnvoi, lue, null, null, null);
    }
}
