package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.AccuseReceptionModel;

public interface GererAccuseReceptionUseCase {

    AccuseReceptionModel generer(Long idCourrier, String destinataireExterne, String nomUtilisateur);

    AccuseReceptionModel marquerEnvoye(Long idAccuse);
}
