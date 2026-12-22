package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.ContactEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierMapper;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.ContactRepositoryPort;
import com.mich.ged.domain.models.ContactModel;

import jakarta.persistence.EntityNotFoundException;

@Component
public class ContactPersistenceAdapter implements ContactRepositoryPort {

    private final SpringDataContactRepository repository;
    private final CourrierMapper mapper;

    public ContactPersistenceAdapter(SpringDataContactRepository repository,
                                     CourrierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ContactModel save(ContactModel contact) {
        ContactEntity saved = repository.save(mapper.toEntity(contact));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public ContactModel update(ContactModel contact) {
        ContactEntity entity = repository.findById(contact.idContact())
            .orElseThrow(() -> new EntityNotFoundException("Contact introuvable"));
        ContactEntity saved = repository.save(mapper.toEntity(contact, entity));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ContactModel> findById(Long idContact) {
        return repository.findById(idContact).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ContactModel> rechercher(String recherche, int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage, Sort.by("nom"));

        Page<ContactEntity> entityPage = (recherche == null || recherche.isBlank())
            ? repository.findAll(pageable)
            : repository.rechercher(recherche.trim(), pageable);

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
    public void deleteById(Long idContact) {
        if (!repository.existsById(idContact)) {
            throw new EntityNotFoundException("Contact introuvable");
        }
        repository.deleteById(idContact);
    }
}
