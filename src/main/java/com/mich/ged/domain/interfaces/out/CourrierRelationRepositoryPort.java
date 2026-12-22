package com.mich.ged.domain.interfaces.out;

import java.util.List;

import com.mich.ged.domain.models.CourrierRelationModel;

public interface CourrierRelationRepositoryPort {

    CourrierRelationModel save(CourrierRelationModel relation);

    List<CourrierRelationModel> findBySource(Long idCourrierSource);

    List<CourrierRelationModel> findByCible(Long idCourrierCible);

    boolean exists(Long idCourrierSource, Long idCourrierCible, com.mich.ged.domain.models.TypeRelationCourrier type);
}
