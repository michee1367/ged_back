package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.VersionReponseModel;

public interface ProjetReponseRepositoryPort {

    ProjetReponseModel save(ProjetReponseModel projet);

    ProjetReponseModel update(ProjetReponseModel projet);

    Optional<ProjetReponseModel> findById(Long idProjetReponse);

    Optional<ProjetReponseModel> findByCourrier(Long idCourrier);

    VersionReponseModel saveVersion(VersionReponseModel version);

    List<VersionReponseModel> findVersionsByProjet(Long idProjetReponse);
}
