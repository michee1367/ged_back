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
@Table(name = "accuses_reception")
public class AccuseReceptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_accuse")
    private Long idAccuse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id", nullable = false)
    private CourrierEntity courrier;

    @Column(name = "numero", nullable = false)
    private String numero;

    @Column(name = "date_generation", nullable = false)
    private LocalDateTime dateGeneration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genere_par_id")
    private UtilisateurEntity generePar;

    @Column(name = "destinataire_externe")
    private String destinataireExterne;

    @Column(name = "envoye", nullable = false)
    private Boolean envoye = false;

    public AccuseReceptionEntity() {
    }

    public Long getIdAccuse() { return idAccuse; }
    public void setIdAccuse(Long idAccuse) { this.idAccuse = idAccuse; }

    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public UtilisateurEntity getGenerePar() { return generePar; }
    public void setGenerePar(UtilisateurEntity generePar) { this.generePar = generePar; }

    public String getDestinataireExterne() { return destinataireExterne; }
    public void setDestinataireExterne(String destinataireExterne) { this.destinataireExterne = destinataireExterne; }

    public Boolean getEnvoye() { return envoye; }
    public void setEnvoye(Boolean envoye) { this.envoye = envoye; }
}
