package com.mich.ged.adapters.out.persistence.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.JournalAuditEntity;

@Repository
public interface SpringDataJournalAuditRepository extends JpaRepository<JournalAuditEntity, Long> {

    Page<JournalAuditEntity> findAllByOrderByDateActionDesc(Pageable pageable);

    Page<JournalAuditEntity> findByEntiteOrderByDateActionDesc(String entite, Pageable pageable);

    Page<JournalAuditEntity> findByEntiteAndIdEntiteOrderByDateActionDesc(
        String entite, Long idEntite, Pageable pageable);
}
