package com.mich.ged.domain.interfaces.out;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import com.mich.ged.domain.dto.CourrierScope;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;

public interface CourrierRepositoryPort {

    CourrierModel save(CourrierModel courrier);

    CourrierModel update(CourrierModel courrier);

    Optional<CourrierModel> findById(Long idCourrier);

    Optional<CourrierModel> findByNumeroChrono(String numeroChrono);

    PagedResult<CourrierModel> findAll(CourrierScope scope, int page, int perPage);

    PagedResult<CourrierModel> findByStatuts(Collection<StatutCourrier> statuts, CourrierScope scope, int page, int perPage);

    long countByStatuts(Collection<StatutCourrier> statuts, CourrierScope scope);

    PagedResult<CourrierModel> rechercher(
        SensCourrier sens,
        StatutCourrier statut,
        Priorite priorite,
        Long idService,
        Long idTypeCourrier,
        LocalDate dateDebut,
        LocalDate dateFin,
        String recherche,
        CourrierScope scope,
        int page,
        int perPage
    );

    java.util.List<CourrierModel> findRelanceCandidates(java.time.LocalDateTime seuil);
    CourrierModel saveRelance(CourrierModel courrier);
}
