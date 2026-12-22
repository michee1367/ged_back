package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.models.VisaModel;

public interface GererVisaUseCase {

    List<VisaModel> demander(Long idCourrier, List<Long> idSignataires, String nomUtilisateur);

    VisaModel viser(Long idVisa, String statut, String commentaire, String nomUtilisateur);

    List<VisaModel> listerParCourrier(Long idCourrier);

    void supprimer(Long idVisa, String nomUtilisateur);
}
