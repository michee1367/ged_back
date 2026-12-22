package com.mich.ged.domain.interfaces.out;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.NotificationModel;

public interface NotificationPort {
    void envoyerNotification(NotificationModel notification);

    PagedResult<NotificationModel> listerParUtilisateur(Long idUtilisateur, int page, int perPage);

    long compterNonLues(Long idUtilisateur);

    NotificationModel marquerLue(Long idNotification, Long idUtilisateur);

    void marquerToutesLues(Long idUtilisateur);
}
