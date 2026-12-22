package com.mich.ged.domain.interfaces.out;

import java.util.Optional;

import com.mich.ged.domain.models.AccuseReceptionModel;

public interface AccuseReceptionRepositoryPort {

    AccuseReceptionModel save(AccuseReceptionModel accuse);

    Optional<AccuseReceptionModel> findById(Long idAccuse);

    Optional<AccuseReceptionModel> findByCourrier(Long idCourrier);
}
