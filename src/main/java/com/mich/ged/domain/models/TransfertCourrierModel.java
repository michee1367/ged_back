package com.mich.ged.domain.models;

import java.time.LocalDateTime;

public record TransfertCourrierModel(
    Long id,
    Long idCourrier,
    ServiceModel serviceSource,
    ServiceModel serviceCible,
    UtilisateurModel responsableCible,
    UtilisateurModel initiateur,
    String statut,
    String observation,
    String motifCloture,
    LocalDateTime dateTransfert,
    LocalDateTime dateCloture,
    UtilisateurModel cloturePar,
    String commentaireModification,
    LocalDateTime dateTraitement,
    UtilisateurModel traitePar,
    LocalDateTime dateModificationDemandee,
    UtilisateurModel modificationDemandeePar
) {
    public boolean estEnCours() { return StatutTransfert.EN_COURS.name().equals(statut); }
    public boolean estActif() { return !StatutTransfert.CLOTURE.name().equals(statut); }

    public TransfertCourrierModel withStatut(StatutTransfert s) {
        return withStatut(s.name());
    }

    public TransfertCourrierModel withStatut(String s) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            s, observation, motifCloture, dateTransfert, dateCloture, cloturePar, commentaireModification,
            dateTraitement, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withMotifCloture(String m) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, m, dateTransfert, dateCloture, cloturePar, commentaireModification,
            dateTraitement, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withDateCloture(LocalDateTime d) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, d, cloturePar, commentaireModification,
            dateTraitement, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withCloturePar(UtilisateurModel u) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, u, commentaireModification,
            dateTraitement, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withCommentaireModification(String c) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, cloturePar, c,
            dateTraitement, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withDateTraitement(LocalDateTime d) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, cloturePar, commentaireModification,
            d, traitePar, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withTraitePar(UtilisateurModel u) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, cloturePar, commentaireModification,
            dateTraitement, u, dateModificationDemandee, modificationDemandeePar);
    }

    public TransfertCourrierModel withDateModificationDemandee(LocalDateTime d) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, cloturePar, commentaireModification,
            dateTraitement, traitePar, d, modificationDemandeePar);
    }

    public TransfertCourrierModel withModificationDemandeePar(UtilisateurModel u) {
        return new TransfertCourrierModel(id, idCourrier, serviceSource, serviceCible, responsableCible, initiateur,
            statut, observation, motifCloture, dateTransfert, dateCloture, cloturePar, commentaireModification,
            dateTraitement, traitePar, dateModificationDemandee, u);
    }
}
