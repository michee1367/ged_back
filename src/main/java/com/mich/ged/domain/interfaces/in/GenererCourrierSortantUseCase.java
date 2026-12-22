package com.mich.ged.domain.interfaces.in;

import com.mich.ged.domain.models.CourrierModel;

public interface GenererCourrierSortantUseCase {

    CourrierModel genererDepuisProjet(Long idProjetReponse, GenererSortantCommand command, String nomUtilisateur);

    record GenererSortantCommand(Long idTypeCourrier, Long idDestinataire, String objet) {}
}
