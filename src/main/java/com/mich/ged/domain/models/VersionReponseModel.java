package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * VersionReponseModel
 */
public record VersionReponseModel(
    Long idVersion,
    Long idProjetReponse,
    Integer numeroVersion,
    String contenuHtml,
    String contenuTexte,
    UtilisateurModel auteur,
    LocalDateTime dateVersion
) {
}
