package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.VersionReponseEntity;

@Repository
public interface SpringDataVersionReponseRepository extends JpaRepository<VersionReponseEntity, Long> {

    List<VersionReponseEntity> findByProjetReponse_IdProjetReponseOrderByNumeroVersionDesc(Long idProjetReponse);
}
