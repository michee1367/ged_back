package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.AvisEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierWorkflowMapper;
import com.mich.ged.domain.interfaces.out.AvisRepositoryPort;
import com.mich.ged.domain.models.AvisModel;

@Component
public class AvisPersistenceAdapter implements AvisRepositoryPort {

    private final SpringDataAvisRepository repository;
    private final CourrierWorkflowMapper mapper;

    public AvisPersistenceAdapter(SpringDataAvisRepository repository, CourrierWorkflowMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AvisModel save(AvisModel avis) {
        AvisEntity entity = mapper.toEntity(avis);
        AvisEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AvisModel> findById(Long idAvis) {
        return repository.findById(idAvis).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvisModel> findByCourrier(Long idCourrier) {
        return repository.findByCourrier_IdCourrierOrderByDateDemandeDesc(idCourrier)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }
}
