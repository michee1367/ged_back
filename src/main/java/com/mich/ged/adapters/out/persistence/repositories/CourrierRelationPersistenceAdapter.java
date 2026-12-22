package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.entities.CourrierRelationEntity;
import com.mich.ged.domain.interfaces.out.CourrierRelationRepositoryPort;
import com.mich.ged.domain.models.CourrierRelationModel;
import com.mich.ged.domain.models.TypeRelationCourrier;

@Component
public class CourrierRelationPersistenceAdapter implements CourrierRelationRepositoryPort {

    private final SpringDataCourrierRelationRepository repository;

    public CourrierRelationPersistenceAdapter(SpringDataCourrierRelationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public CourrierRelationModel save(CourrierRelationModel relation) {
        CourrierRelationEntity entity = new CourrierRelationEntity();
        entity.setCourrierSource(courrierRef(relation.idCourrierSource()));
        entity.setCourrierCible(courrierRef(relation.idCourrierCible()));
        entity.setTypeRelation(relation.typeRelation());
        entity.setIdUtilisateur(relation.idUtilisateur());
        entity.setDateCreation(relation.dateCreation());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourrierRelationModel> findBySource(Long idCourrierSource) {
        return repository.findByCourrierSource_IdCourrier(idCourrierSource)
            .stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourrierRelationModel> findByCible(Long idCourrierCible) {
        return repository.findByCourrierCible_IdCourrier(idCourrierCible)
            .stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long idCourrierSource, Long idCourrierCible, TypeRelationCourrier type) {
        return repository
            .findByCourrierSource_IdCourrierAndCourrierCible_IdCourrierAndTypeRelation(
                idCourrierSource, idCourrierCible, type)
            .isPresent();
    }

    private CourrierEntity courrierRef(Long id) {
        if (id == null) return null;
        CourrierEntity courrier = new CourrierEntity();
        courrier.setIdCourrier(id);
        return courrier;
    }

    private CourrierRelationModel toDomain(CourrierRelationEntity entity) {
        return new CourrierRelationModel(
            entity.getIdRelation(),
            entity.getCourrierSource() != null ? entity.getCourrierSource().getIdCourrier() : null,
            entity.getCourrierCible() != null ? entity.getCourrierCible().getIdCourrier() : null,
            entity.getTypeRelation(),
            entity.getIdUtilisateur(),
            entity.getDateCreation()
        );
    }
}
