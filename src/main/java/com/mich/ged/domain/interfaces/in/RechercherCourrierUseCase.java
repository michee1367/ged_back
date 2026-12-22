package com.mich.ged.domain.interfaces.in;

import java.time.LocalDate;
import java.util.List;

import com.mich.ged.domain.dto.CourrierScope;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;

public interface RechercherCourrierUseCase {

    CourrierModel un(Long idCourrier);

    PagedResult<CourrierModel> tous(CourrierScope scope, int page, int perPage);

    PagedResult<CourrierModel> rechercher(CourrierQuery query, CourrierScope scope);

    PagedResult<CourrierModel> bannette(String code, CourrierScope scope, int page, int perPage);

    List<BannetteCompteur> bannettes(CourrierScope scope);

    record BannetteCompteur(String code, long total) {
    }

    record CourrierQuery(
        SensCourrier sens,
        StatutCourrier statut,
        Priorite priorite,
        Long idService,
        Long idTypeCourrier,
        LocalDate dateDebut,
        LocalDate dateFin,
        String recherche,
        int page,
        int perPage
    ) {
    }
}
