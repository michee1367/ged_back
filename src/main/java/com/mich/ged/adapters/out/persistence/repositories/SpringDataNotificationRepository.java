package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.NotificationEntity;

@Repository
public interface SpringDataNotificationRepository extends JpaRepository<NotificationEntity, Long> {

    Page<NotificationEntity> findByDestinataire_IdUtilisateurOrderByDateEnvoiDesc(
        Long idUtilisateur, Pageable pageable);

    long countByDestinataire_IdUtilisateurAndLueFalse(Long idUtilisateur);

    Optional<NotificationEntity> findByIdNotificationAndDestinataire_IdUtilisateur(
        Long idNotification, Long idUtilisateur);

    @Modifying
    @Query("update NotificationEntity n set n.lue = true "
            + "where n.destinataire.idUtilisateur = :idUtilisateur and n.lue = false")
    int marquerToutesLues(@Param("idUtilisateur") Long idUtilisateur);
}
