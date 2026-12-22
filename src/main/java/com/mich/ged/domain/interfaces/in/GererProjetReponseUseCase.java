package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.VersionReponseModel;

public interface GererProjetReponseUseCase {

    ProjetReponseModel enregistrer(Long idCourrier, String contenuHtml, String contenuTexte, String nomUtilisateur);

    ProjetReponseModel valider(Long idProjetReponse, String nomUtilisateur);

    ProjetReponseModel getByCourrier(Long idCourrier);

    ProjetReponseModel get(Long idProjetReponse);

    List<VersionReponseModel> listerVersions(Long idProjetReponse);
}
