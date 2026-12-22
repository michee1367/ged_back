package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.CompteurChronoEntity;
import com.mich.ged.domain.models.SensCourrier;

import jakarta.persistence.LockModeType;

@Repository
public interface SpringDataCompteurChronoRepository extends JpaRepository<CompteurChronoEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CompteurChronoEntity c where c.annee = :annee and c.sens = :sens")
    Optional<CompteurChronoEntity> findForUpdate(@Param("annee") int annee, @Param("sens") SensCourrier sens);
}
