package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mich.ged.adapters.out.persistence.entities.TransfertCourrierEntity;

public interface TransfertCourrierJpaRepository extends JpaRepository<TransfertCourrierEntity, Long> {
    Optional<TransfertCourrierEntity> findFirstByCourrierIdCourrierAndStatutOrderByDateTransfertDesc(Long idCourrier, String statut);
    Optional<TransfertCourrierEntity> findFirstByCourrierIdCourrierAndStatutNotOrderByDateTransfertDesc(Long idCourrier, String statut);
    List<TransfertCourrierEntity> findByCourrierIdCourrierOrderByDateTransfertDesc(Long idCourrier);
}
