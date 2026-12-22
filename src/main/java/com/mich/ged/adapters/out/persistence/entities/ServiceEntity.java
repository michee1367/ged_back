package com.mich.ged.adapters.out.persistence.entities;
import java.util.ArrayList;
import java.util.List;

import com.mich.ged.domain.models.TypeService;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idService;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_service", nullable = false, length = 30)
    private TypeService typeService = TypeService.SERVICE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ServiceEntity parent;

    // 1 Service -> 0..* Utilisateurs
    @OneToMany(mappedBy = "service")
    private List<UtilisateurEntity> utilisateurs = new ArrayList<>();

    // 1 Service -> 0..* Dossiers (destinataire principal)
    /*@OneToMany(mappedBy = "serviceDestinataire")
    private List<DossierEntity> dossiersRecus = new ArrayList<>();*/

    public ServiceEntity() {
    }

    public ServiceEntity(String nom, String code) {
        this.nom = nom;
        this.code = code;
    }

    // Getters et Setters
    public Long getIdService() { return idService; }
    public void setIdService(Long idService) { this.idService = idService; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public TypeService getTypeService() { return typeService; }
    public void setTypeService(TypeService typeService) { this.typeService = typeService; }

    public ServiceEntity getParent() { return parent; }
    public void setParent(ServiceEntity parent) { this.parent = parent; }

    public List<UtilisateurEntity> getUtilisateurs() { return utilisateurs; }
    public void setUtilisateurs(List<UtilisateurEntity> utilisateurs) { this.utilisateurs = utilisateurs; }
    /* 
    public List<DossierEntity> getDossiersRecus() { return dossiersRecus; }
    public void setDossiersRecus(List<DossierEntity> dossiersRecus) { this.dossiersRecus = dossiersRecus; }*/
}
