package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "versions_reponse")
public class VersionReponseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_version")
    private Long idVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_reponse_id", nullable = false)
    private ProjetReponseEntity projetReponse;

    @Column(name = "numero_version", nullable = false)
    private Integer numeroVersion;

    @Column(name = "contenu_html", columnDefinition = "TEXT")
    private String contenuHtml;

    @Column(name = "contenu_texte", columnDefinition = "TEXT")
    private String contenuTexte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private UtilisateurEntity auteur;

    @Column(name = "date_version", nullable = false)
    private LocalDateTime dateVersion;

    public VersionReponseEntity() {
    }

    public Long getIdVersion() { return idVersion; }
    public void setIdVersion(Long idVersion) { this.idVersion = idVersion; }

    public ProjetReponseEntity getProjetReponse() { return projetReponse; }
    public void setProjetReponse(ProjetReponseEntity projetReponse) { this.projetReponse = projetReponse; }

    public Integer getNumeroVersion() { return numeroVersion; }
    public void setNumeroVersion(Integer numeroVersion) { this.numeroVersion = numeroVersion; }

    public String getContenuHtml() { return contenuHtml; }
    public void setContenuHtml(String contenuHtml) { this.contenuHtml = contenuHtml; }

    public String getContenuTexte() { return contenuTexte; }
    public void setContenuTexte(String contenuTexte) { this.contenuTexte = contenuTexte; }

    public UtilisateurEntity getAuteur() { return auteur; }
    public void setAuteur(UtilisateurEntity auteur) { this.auteur = auteur; }

    public LocalDateTime getDateVersion() { return dateVersion; }
    public void setDateVersion(LocalDateTime dateVersion) { this.dateVersion = dateVersion; }
}
