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
@Table(name = "visas")
public class VisaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_visa")
    private Long idVisa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id", nullable = false)
    private CourrierEntity courrier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signataire_id")
    private UtilisateurEntity signataire;

    @Column(name = "ordre", nullable = false)
    private Integer ordre = 1;

    @Column(name = "statut", nullable = false)
    private String statut = "EN_ATTENTE";

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "date_visa")
    private LocalDateTime dateVisa;

    public VisaEntity() {
    }

    public Long getIdVisa() { return idVisa; }
    public void setIdVisa(Long idVisa) { this.idVisa = idVisa; }

    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }

    public UtilisateurEntity getSignataire() { return signataire; }
    public void setSignataire(UtilisateurEntity signataire) { this.signataire = signataire; }

    public Integer getOrdre() { return ordre; }
    public void setOrdre(Integer ordre) { this.ordre = ordre; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDateTime getDateVisa() { return dateVisa; }
    public void setDateVisa(LocalDateTime dateVisa) { this.dateVisa = dateVisa; }
}
