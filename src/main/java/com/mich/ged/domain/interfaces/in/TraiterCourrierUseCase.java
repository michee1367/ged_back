package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.StatutCourrier;

public interface TraiterCourrierUseCase {

    CourrierModel traiter(Long idCourrier, String nomUtilisateur);

    CourrierModel classer(Long idCourrier, Long idClassification, String nomUtilisateur);

    CourrierModel changerStatut(Long idCourrier, StatutCourrier statut, String nomUtilisateur);
}
