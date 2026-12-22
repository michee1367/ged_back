package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.AccuseReceptionEntity;

@Repository
public interface SpringDataAccuseReceptionRepository extends JpaRepository<AccuseReceptionEntity, Long> {

    Optional<AccuseReceptionEntity> findFirstByCourrier_IdCourrierOrderByDateGenerationDesc(Long idCourrier);
}
