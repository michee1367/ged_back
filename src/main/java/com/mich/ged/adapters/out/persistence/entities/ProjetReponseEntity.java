package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDateTime;

import com.mich.ged.domain.models.StatutReponse;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "projets_reponse")
public class ProjetReponseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_projet_reponse")
    private Long idProjetReponse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id", nullable = false)
    private CourrierEntity courrier;

    @Column(name = "contenu_html", columnDefinition = "TEXT")
    private String contenuHtml;

    @Column(name = "contenu_texte", columnDefinition = "TEXT")
    private String contenuTexte;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReponse statut = StatutReponse.BROUILLON;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private UtilisateurEntity auteur;

    @Column(name = "version_courante", nullable = false)
    private Integer versionCourante = 0;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    public ProjetReponseEntity() {
    }

    public Long getIdProjetReponse() { return idProjetReponse; }
    public void setIdProjetReponse(Long idProjetReponse) { this.idProjetReponse = idProjetReponse; }

    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }

    public String getContenuHtml() { return contenuHtml; }
    public void setContenuHtml(String contenuHtml) { this.contenuHtml = contenuHtml; }

    public String getContenuTexte() { return contenuTexte; }
    public void setContenuTexte(String contenuTexte) { this.contenuTexte = contenuTexte; }

    public StatutReponse getStatut() { return statut; }
    public void setStatut(StatutReponse statut) { this.statut = statut; }

    public UtilisateurEntity getAuteur() { return auteur; }
    public void setAuteur(UtilisateurEntity auteur) { this.auteur = auteur; }

    public Integer getVersionCourante() { return versionCourante; }
    public void setVersionCourante(Integer versionCourante) { this.versionCourante = versionCourante; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }
}
