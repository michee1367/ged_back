package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.CourrierModel;

public interface EnvoyerCloturerCourrierUseCase {

    CourrierModel envoyer(Long idCourrier, String nomUtilisateur);

    CourrierModel cloturer(Long idCourrier, String nomUtilisateur);
}
