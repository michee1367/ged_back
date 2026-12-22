package com.mich.ged.domain.interfaces.out;

import java.util.List;

import com.mich.ged.domain.models.DocumentAuditModel;

public interface DocumentAuditRepositoryPort {
    DocumentAuditModel save(DocumentAuditModel audit);
    List<DocumentAuditModel> findByDocument(Long idDocument);
}
