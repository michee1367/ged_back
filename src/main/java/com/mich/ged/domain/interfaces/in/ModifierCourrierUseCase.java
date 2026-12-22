package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.CourrierModel;

public interface ModifierCourrierUseCase {
    CourrierModel modifier(Long idCourrier, EnregistrerCourrierUseCase.EnregistrerCourrierCommand command, String nomUtilisateur);
}
