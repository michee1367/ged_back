package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.AccuseReceptionEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierWorkflowMapper;
import com.mich.ged.domain.interfaces.out.AccuseReceptionRepositoryPort;
import com.mich.ged.domain.models.AccuseReceptionModel;

@Component
public class AccuseReceptionPersistenceAdapter implements AccuseReceptionRepositoryPort {

    private final SpringDataAccuseReceptionRepository repository;
    private final CourrierWorkflowMapper mapper;

    public AccuseReceptionPersistenceAdapter(SpringDataAccuseReceptionRepository repository, CourrierWorkflowMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AccuseReceptionModel save(AccuseReceptionModel accuse) {
        AccuseReceptionEntity entity = mapper.toEntity(accuse);
        AccuseReceptionEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccuseReceptionModel> findById(Long idAccuse) {
        return repository.findById(idAccuse).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccuseReceptionModel> findByCourrier(Long idCourrier) {
        return repository.findFirstByCourrier_IdCourrierOrderByDateGenerationDesc(idCourrier)
            .map(mapper::toDomain);
    }
}
