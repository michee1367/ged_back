package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.models.TransfertCourrierModel;

public interface TransfertCourrierRepositoryPort {
    TransfertCourrierModel save(TransfertCourrierModel transfert);
    Optional<TransfertCourrierModel> findById(Long id);
    Optional<TransfertCourrierModel> findEnCoursByCourrier(Long idCourrier);
    Optional<TransfertCourrierModel> findActifByCourrier(Long idCourrier);
    List<TransfertCourrierModel> findByCourrier(Long idCourrier);
}
