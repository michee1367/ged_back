package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.mappers.GenericMapper;
import com.mich.ged.domain.interfaces.out.DocumentAuditRepositoryPort;
import com.mich.ged.domain.models.DocumentAuditModel;

@Component
public class DocumentAuditPersistenceAdapter implements DocumentAuditRepositoryPort {

    private final SpringDataDocumentAuditRepository repository;
    private final GenericMapper mapper;

    public DocumentAuditPersistenceAdapter(SpringDataDocumentAuditRepository repository,
                                           GenericMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public DocumentAuditModel save(DocumentAuditModel audit) {
        return mapper.toDomain(repository.save(mapper.toEntity(audit)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentAuditModel> findByDocument(Long idDocument) {
        return repository.findByDocument_IdOrderByDateActionDesc(idDocument)
            .stream().map(mapper::toDomain).toList();
    }
}
