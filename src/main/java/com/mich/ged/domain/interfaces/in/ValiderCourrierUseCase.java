package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.CourrierModel;

public interface ValiderCourrierUseCase {

    CourrierModel valider(Long idCourrier, String nomUtilisateur);

    CourrierModel rejeter(Long idCourrier, String motif, String nomUtilisateur);
}
