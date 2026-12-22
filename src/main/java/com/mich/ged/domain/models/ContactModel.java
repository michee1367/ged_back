package com.mich.ged.domain.models;

/**
 * ContactModel
 */
public record ContactModel(
    Long idContact,
    String nom,
    String prenom,
    String organisation,
    String email,
    String telephone,
    String adresse,
    TypeContact typeContact,
    Boolean actif
) {
    public String nomAffichage() {
        if (organisation != null && !organisation.isBlank()) {
            return organisation;
        }
        StringBuilder sb = new StringBuilder();
        if (prenom != null && !prenom.isBlank()) {
            sb.append(prenom).append(' ');
        }
        if (nom != null && !nom.isBlank()) {
            sb.append(nom);
        }
        String resultat = sb.toString().trim();
        return resultat.isBlank() ? "Contact #" + idContact : resultat;
    }
}
