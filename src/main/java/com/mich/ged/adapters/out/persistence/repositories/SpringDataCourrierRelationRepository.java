package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.CourrierRelationEntity;
import com.mich.ged.domain.models.TypeRelationCourrier;

@Repository
public interface SpringDataCourrierRelationRepository extends JpaRepository<CourrierRelationEntity, Long> {

    List<CourrierRelationEntity> findByCourrierSource_IdCourrier(Long idCourrier);

    List<CourrierRelationEntity> findByCourrierCible_IdCourrier(Long idCourrier);

    Optional<CourrierRelationEntity> findByCourrierSource_IdCourrierAndCourrierCible_IdCourrierAndTypeRelation(
        Long idSource, Long idCible, TypeRelationCourrier type);
}
