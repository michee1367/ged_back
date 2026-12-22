package com.mich.ged.adapters.out.persistence.entities;

import com.mich.ged.domain.models.SensCourrier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "compteurs_chrono",
    uniqueConstraints = @UniqueConstraint(name = "uq_compteur_annee_sens", columnNames = {"annee", "sens"})
)
public class CompteurChronoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_compteur")
    private Long idCompteur;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Enumerated(EnumType.STRING)
    @Column(name = "sens", nullable = false)
    private SensCourrier sens;

    @Column(name = "dernier_numero", nullable = false)
    private long dernierNumero;

    public CompteurChronoEntity() {
    }

    public Long getIdCompteur() { return idCompteur; }
    public void setIdCompteur(Long idCompteur) { this.idCompteur = idCompteur; }

    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }

    public SensCourrier getSens() { return sens; }
    public void setSens(SensCourrier sens) { this.sens = sens; }

    public long getDernierNumero() { return dernierNumero; }
    public void setDernierNumero(long dernierNumero) { this.dernierNumero = dernierNumero; }
}
