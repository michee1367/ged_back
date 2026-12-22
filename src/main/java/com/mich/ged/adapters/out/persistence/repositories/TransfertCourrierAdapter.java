package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.mappers.TransfertCourrierMapper;
import com.mich.ged.domain.interfaces.out.TransfertCourrierRepositoryPort;
import com.mich.ged.domain.models.TransfertCourrierModel;

@Component
public class TransfertCourrierAdapter implements TransfertCourrierRepositoryPort {

    private final TransfertCourrierJpaRepository repo;
    private final TransfertCourrierMapper mapper;

    public TransfertCourrierAdapter(TransfertCourrierJpaRepository repo, TransfertCourrierMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public TransfertCourrierModel save(TransfertCourrierModel transfert) {
        return mapper.toDomain(repo.save(mapper.toEntity(transfert)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransfertCourrierModel> findById(Long id) {
        return repo.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransfertCourrierModel> findEnCoursByCourrier(Long idCourrier) {
        return repo.findFirstByCourrierIdCourrierAndStatutOrderByDateTransfertDesc(idCourrier, "EN_COURS").map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransfertCourrierModel> findActifByCourrier(Long idCourrier) {
        return repo.findFirstByCourrierIdCourrierAndStatutNotOrderByDateTransfertDesc(idCourrier, "CLOTURE").map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransfertCourrierModel> findByCourrier(Long idCourrier) {
        return repo.findByCourrierIdCourrierOrderByDateTransfertDesc(idCourrier).stream().map(mapper::toDomain).toList();
    }
}
