package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;

@Repository
public interface SpringDataCourrierRepository
        extends JpaRepository<CourrierEntity, Long>, JpaSpecificationExecutor<CourrierEntity> {

    Optional<CourrierEntity> findByNumeroChrono(String numeroChrono);

    @org.springframework.data.jpa.repository.Query("select c from CourrierEntity c where c.statut not in ('CLOTURE','ENVOYE') and c.dateDernierChangementStatut < :seuil and (c.derniereRelanceAt is null or c.derniereRelanceAt < :seuil)")
    java.util.List<CourrierEntity> findRelanceCandidates(@org.springframework.data.repository.query.Param("seuil") java.time.LocalDateTime seuil);
}
