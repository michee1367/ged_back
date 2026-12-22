package com.mich.ged.adapters.out.persistence.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.NotificationEntity;
import com.mich.ged.adapters.out.persistence.mappers.GenericMapper;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.models.NotificationModel;

import jakarta.persistence.EntityNotFoundException;

@Component
public class NotificationAdapter implements NotificationPort {

    private final SpringDataNotificationRepository notificationRepository;
    private final GenericMapper mapper;

    public NotificationAdapter(SpringDataNotificationRepository notificationRepository,
                               GenericMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void envoyerNotification(NotificationModel notification) {
        NotificationEntity entity = mapper.toEntity(notification);
        notificationRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<NotificationModel> listerParUtilisateur(Long idUtilisateur, int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage);
        Page<NotificationEntity> entityPage =
            notificationRepository.findByDestinataire_IdUtilisateurOrderByDateEnvoiDesc(idUtilisateur, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long compterNonLues(Long idUtilisateur) {
        return notificationRepository.countByDestinataire_IdUtilisateurAndLueFalse(idUtilisateur);
    }

    @Override
    @Transactional
    public NotificationModel marquerLue(Long idNotification, Long idUtilisateur) {
        NotificationEntity entity = notificationRepository
            .findByIdNotificationAndDestinataire_IdUtilisateur(idNotification, idUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Notification introuvable"));
        entity.setLue(true);
        return mapper.toDomain(notificationRepository.save(entity));
    }

    @Override
    @Transactional
    public void marquerToutesLues(Long idUtilisateur) {
        notificationRepository.marquerToutesLues(idUtilisateur);
    }
}
