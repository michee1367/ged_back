package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.VisaEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierWorkflowMapper;
import com.mich.ged.domain.interfaces.out.VisaRepositoryPort;
import com.mich.ged.domain.models.VisaModel;

@Component
public class VisaPersistenceAdapter implements VisaRepositoryPort {

    private final SpringDataVisaRepository repository;
    private final CourrierWorkflowMapper mapper;

    public VisaPersistenceAdapter(SpringDataVisaRepository repository, CourrierWorkflowMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public VisaModel save(VisaModel visa) {
        VisaEntity entity = mapper.toEntity(visa);
        VisaEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VisaModel> findById(Long idVisa) {
        return repository.findById(idVisa).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VisaModel> findByCourrier(Long idCourrier) {
        return repository.findByCourrier_IdCourrierOrderByOrdreAsc(idCourrier)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    @Transactional
    public void deleteById(Long idVisa) {
        repository.deleteById(idVisa);
    }
}
