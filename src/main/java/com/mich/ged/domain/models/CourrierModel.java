package com.mich.ged.domain.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CourrierModel
 */
public record CourrierModel(
    Long idCourrier,
    String numeroChrono,
    SensCourrier sens,
    String objet,
    TypeCourrierModel typeCourrier,
    ContactModel expediteur,
    ContactModel destinataire,
    LocalDate dateCourrier,
    LocalDateTime dateArrivee,
    LocalDate echeance,
    Priorite priorite,
    Confidentialite confidentialite,
    StatutCourrier statut,
    ServiceModel serviceTraitant,
    UtilisateurModel agentResponsable,
    UtilisateurModel createur,
    ClassificationNodeModel classification,
    String referenceExterne,
    LocalDateTime dateCreation,
    LocalDateTime dateModification,
    LocalDateTime dateDernierChangementStatut,
    LocalDateTime derniereRelanceAt,
    UtilisateurModel visiteurExterne
) {
    public CourrierModel(
        Long idCourrier,
        String numeroChrono,
        SensCourrier sens,
        String objet,
        TypeCourrierModel typeCourrier,
        ContactModel expediteur,
        ContactModel destinataire,
        LocalDate dateCourrier,
        LocalDateTime dateArrivee,
        LocalDate echeance,
        Priorite priorite,
        Confidentialite confidentialite,
        StatutCourrier statut,
        ServiceModel serviceTraitant,
        UtilisateurModel agentResponsable,
        ClassificationNodeModel classification,
        String referenceExterne,
        LocalDateTime dateCreation,
        LocalDateTime dateModification,
        UtilisateurModel visiteurExterne
    ) {
        this(idCourrier, numeroChrono, sens, objet, typeCourrier, expediteur, destinataire, dateCourrier, dateArrivee,
            echeance, priorite, confidentialite, statut, serviceTraitant, agentResponsable, agentResponsable,
            classification, referenceExterne, dateCreation, dateModification, dateModification != null ? dateModification : dateCreation, null, visiteurExterne);
    }
    public boolean estEnRetard() {
        return echeance != null
            && LocalDate.now().isAfter(echeance)
            && statut != StatutCourrier.CLOTURE
            && statut != StatutCourrier.ENVOYE;
    }
}
