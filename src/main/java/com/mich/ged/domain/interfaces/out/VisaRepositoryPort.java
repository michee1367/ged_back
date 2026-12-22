package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.models.VisaModel;

public interface VisaRepositoryPort {

    VisaModel save(VisaModel visa);

    Optional<VisaModel> findById(Long idVisa);

    List<VisaModel> findByCourrier(Long idCourrier);

    void deleteById(Long idVisa);
}
