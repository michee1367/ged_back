package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.DocumentAuditEntity;

@Repository
public interface SpringDataDocumentAuditRepository extends JpaRepository<DocumentAuditEntity, Long> {

    List<DocumentAuditEntity> findByDocument_IdOrderByDateActionDesc(Long idDocument);
}
