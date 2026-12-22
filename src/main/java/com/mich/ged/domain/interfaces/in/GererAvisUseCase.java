package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.models.AvisModel;

public interface GererAvisUseCase {

    AvisModel demander(Long idCourrier, Long idDestinataire, String instruction, String nomUtilisateur);

    AvisModel repondre(Long idAvis, String reponse, String nomUtilisateur);

    List<AvisModel> listerParCourrier(Long idCourrier);
}
