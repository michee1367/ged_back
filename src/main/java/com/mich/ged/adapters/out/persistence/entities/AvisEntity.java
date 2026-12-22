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
@Table(name = "avis")
public class AvisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_avis")
    private Long idAvis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id", nullable = false)
    private CourrierEntity courrier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id")
    private UtilisateurEntity demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id")
    private UtilisateurEntity destinataire;

    @Column(name = "instruction", columnDefinition = "TEXT")
    private String instruction;

    @Column(name = "reponse", columnDefinition = "TEXT")
    private String reponse;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Column(name = "date_reponse")
    private LocalDateTime dateReponse;

    @Column(name = "statut", nullable = false)
    private String statut = "DEMANDE";

    public AvisEntity() {
    }

    public Long getIdAvis() { return idAvis; }
    public void setIdAvis(Long idAvis) { this.idAvis = idAvis; }

    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }

    public UtilisateurEntity getDemandeur() { return demandeur; }
    public void setDemandeur(UtilisateurEntity demandeur) { this.demandeur = demandeur; }

    public UtilisateurEntity getDestinataire() { return destinataire; }
    public void setDestinataire(UtilisateurEntity destinataire) { this.destinataire = destinataire; }

    public String getInstruction() { return instruction; }
    public void setInstruction(String instruction) { this.instruction = instruction; }

    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }

    public LocalDateTime getDateDemande() { return dateDemande; }
    public void setDateDemande(LocalDateTime dateDemande) { this.dateDemande = dateDemande; }

    public LocalDateTime getDateReponse() { return dateReponse; }
    public void setDateReponse(LocalDateTime dateReponse) { this.dateReponse = dateReponse; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
