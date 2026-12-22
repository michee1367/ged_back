package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * ProjetReponseModel
 */
public record ProjetReponseModel(
    Long idProjetReponse,
    CourrierModel courrier,
    String contenuHtml,
    String contenuTexte,
    StatutReponse statut,
    UtilisateurModel auteur,
    Integer versionCourante,
    LocalDateTime dateCreation,
    LocalDateTime dateModification
) {
}
