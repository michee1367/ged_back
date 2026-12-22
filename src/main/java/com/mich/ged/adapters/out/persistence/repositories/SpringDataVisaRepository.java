package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.VisaEntity;

@Repository
public interface SpringDataVisaRepository extends JpaRepository<VisaEntity, Long> {

    List<VisaEntity> findByCourrier_IdCourrierOrderByOrdreAsc(Long idCourrier);
}
