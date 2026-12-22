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

@Entity
@Table(name = "types_courrier")
public class TypeCourrierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_courrier")
    private Long idTypeCourrier;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "sens", nullable = false)
    private SensCourrier sens;

    @Column(name = "delai_traitement_jours")
    private Integer delaiTraitementJours;

    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public TypeCourrierEntity() {
    }

    public Long getIdTypeCourrier() { return idTypeCourrier; }
    public void setIdTypeCourrier(Long idTypeCourrier) { this.idTypeCourrier = idTypeCourrier; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public SensCourrier getSens() { return sens; }
    public void setSens(SensCourrier sens) { this.sens = sens; }

    public Integer getDelaiTraitementJours() { return delaiTraitementJours; }
    public void setDelaiTraitementJours(Integer delaiTraitementJours) { this.delaiTraitementJours = delaiTraitementJours; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
}
