package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.ClassificationNodeEntity;
import com.mich.ged.adapters.out.persistence.mappers.GenericMapper;
import com.mich.ged.domain.interfaces.out.ClassificationRepositoryPort;
import com.mich.ged.domain.models.ClassificationNodeModel;

@Component
public class ClassificationPersistenceAdapter implements ClassificationRepositoryPort {

    private final SpringDataClassificationRepository repository;
    private final GenericMapper mapper;

    public ClassificationPersistenceAdapter(SpringDataClassificationRepository repository,
                                            GenericMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ClassificationNodeModel save(ClassificationNodeModel node) {
        return mapper.toDomain(repository.save(mapper.toEntity(node)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClassificationNodeModel> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassificationNodeModel> tous() {
        return repository.findAllByOrderByOrdreAscLibelleAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassificationNodeModel> findByParent(Long idParent) {
        List<ClassificationNodeEntity> nodes = idParent == null
            ? repository.findByParentIsNullOrderByOrdreAscLibelleAsc()
            : repository.findByParent_IdOrderByOrdreAscLibelleAsc(idParent);
        return nodes.stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeCode(Long idParent, String code) {
        if (idParent == null) {
            return repository.countRacineByCode(code) > 0;
        }
        return repository.countByParentAndCode(idParent, code) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public long countEnfants(Long idParent) {
        return repository.countByParent(idParent);
    }
}
