package com.mich.ged.domain.models;

import java.time.LocalDateTime;

/**
 * Document GED. Peut être rattaché à un courrier (provenance) et/ou classé dans le plan GED.
 */
public record DocumentModel(
    Long idDocument,
    String nomFichier,
    String cheminStockage,
    LocalDateTime dateAjout,
    String format,
    DossierModel dossier,
    Long idCourrier,
    String typeDocument,
    ClassificationNodeModel classification,
    OrigineDocument origine,
    StatutDocumentaire statutDocumentaire,
    Confidentialite confidentialite,
    UtilisateurModel auteur,
    ServiceModel serviceProprietaire,
    String description,
    String motsCles,
    String hashSha256,
    LocalDateTime dateVersement,
    LocalDateTime dateArchivage
) {
}
