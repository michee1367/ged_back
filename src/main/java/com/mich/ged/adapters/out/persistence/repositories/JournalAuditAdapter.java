package com.mich.ged.adapters.out.persistence.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.JournalAuditEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierMapper;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.models.JournalAuditModel;

@Component
public class JournalAuditAdapter implements JournalAuditPort {

    private final SpringDataJournalAuditRepository repository;
    private final CourrierMapper mapper;

    public JournalAuditAdapter(SpringDataJournalAuditRepository repository,
                               CourrierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void enregistrer(JournalAuditModel entree) {
        repository.save(mapper.toEntity(entree));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<JournalAuditModel> lister(String entite, Long idEntite, int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage);

        Page<JournalAuditEntity> entityPage;
        if (entite != null && idEntite != null) {
            entityPage = repository.findByEntiteAndIdEntiteOrderByDateActionDesc(entite, idEntite, pageable);
        } else if (entite != null) {
            entityPage = repository.findByEntiteOrderByDateActionDesc(entite, pageable);
        } else {
            entityPage = repository.findAllByOrderByDateActionDesc(pageable);
        }

        return new PagedResult<>(
            entityPage.getContent().stream().map(mapper::toDomain).toList(),
            entityPage.getNumber() + 1,
            entityPage.getSize(),
            entityPage.getTotalElements(),
            entityPage.getTotalPages(),
            entityPage.isLast()
        );
    }
}
