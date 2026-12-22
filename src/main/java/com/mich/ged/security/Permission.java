package com.mich.ged.security;

/**
 * Catalogue des permissions fonctionnelles.
 *
 * Les permissions sont attribuées aux rôles (matrice configurable en base) puis
 * exposées comme autorités Spring Security {@code PERM_<NOM>}.
 */
public enum Permission {
    COURRIER_LIRE,
    COURRIER_CREER,
    COURRIER_VALIDER,
    COURRIER_REJETER,
    COURRIER_TRAITER,
    COURRIER_ENVOYER,
    COURRIER_CLOTURER,
    COURRIER_GENERER_SORTANT,

    AVIS_DEMANDER,
    AVIS_REPONDRE,

    VISA_DEMANDER,
    VISA_SIGNER,

    PROJET_REDIGER,
    PROJET_VALIDER,

    DOCUMENT_LIRE,
    DOCUMENT_AJOUTER,
    DOCUMENT_MODIFIER,
    DOCUMENT_VERSER,
    DOCUMENT_ARCHIVER,
    CLASSIFICATION_GERER,

    AR_GENERER,
    AR_MARQUER_ENVOYE,

    JOURNAL_LIRE,

    UTILISATEUR_LIRE,
    UTILISATEUR_GERER,
    SERVICE_GERER,
    REFERENTIEL_GERER,

    DASHBOARD_LIRE
}
