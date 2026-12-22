package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.models.AvisModel;

public interface AvisRepositoryPort {

    AvisModel save(AvisModel avis);

    Optional<AvisModel> findById(Long idAvis);

    List<AvisModel> findByCourrier(Long idCourrier);
}
