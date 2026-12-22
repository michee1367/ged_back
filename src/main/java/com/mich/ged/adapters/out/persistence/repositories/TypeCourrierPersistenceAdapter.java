package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.TypeCourrierEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierMapper;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.TypeCourrierRepositoryPort;
import com.mich.ged.domain.models.TypeCourrierModel;

import jakarta.persistence.EntityNotFoundException;

@Component
public class TypeCourrierPersistenceAdapter implements TypeCourrierRepositoryPort {

    private final SpringDataTypeCourrierRepository repository;
    private final CourrierMapper mapper;

    public TypeCourrierPersistenceAdapter(SpringDataTypeCourrierRepository repository,
                                          CourrierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public TypeCourrierModel save(TypeCourrierModel typeCourrier) {
        TypeCourrierEntity saved = repository.save(mapper.toEntity(typeCourrier));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public TypeCourrierModel update(TypeCourrierModel typeCourrier) {
        TypeCourrierEntity entity = repository.findById(typeCourrier.idTypeCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Type de courrier introuvable"));
        TypeCourrierEntity saved = repository.save(mapper.toEntity(typeCourrier, entity));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeCourrierModel> findById(Long idTypeCourrier) {
        return repository.findById(idTypeCourrier).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeCourrierModel> findByCode(String code) {
        return repository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCode(String code) {
        return repository.existsByCode(code);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeCourrierModel> findAll() {
        return repository.findAll(Sort.by("libelle")).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TypeCourrierModel> findAll(int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage, Sort.by("libelle"));
        Page<TypeCourrierEntity> entityPage = repository.findAll(pageable);
        return new PagedResult<>(
            entityPage.getContent().stream().map(mapper::toDomain).toList(),
            entityPage.getNumber() + 1,
            entityPage.getSize(),
            entityPage.getTotalElements(),
            entityPage.getTotalPages(),
            entityPage.isLast()
        );
    }

    @Override
    @Transactional
    public void deleteById(Long idTypeCourrier) {
        if (!repository.existsById(idTypeCourrier)) {
            throw new EntityNotFoundException("Type de courrier introuvable");
        }
        repository.deleteById(idTypeCourrier);
    }
}
