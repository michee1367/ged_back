package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.AvisEntity;

@Repository
public interface SpringDataAvisRepository extends JpaRepository<AvisEntity, Long> {

    List<AvisEntity> findByCourrier_IdCourrierOrderByDateDemandeDesc(Long idCourrier);
}
