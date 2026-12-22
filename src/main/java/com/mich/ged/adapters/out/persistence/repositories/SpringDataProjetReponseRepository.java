package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.ProjetReponseEntity;

@Repository
public interface SpringDataProjetReponseRepository extends JpaRepository<ProjetReponseEntity, Long> {

    Optional<ProjetReponseEntity> findFirstByCourrier_IdCourrierOrderByDateModificationDesc(Long idCourrier);
}
