package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDateTime;

import com.mich.ged.domain.models.TypeRelationCourrier;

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
@Table(name = "courrier_relation")
public class CourrierRelationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_relation")
    private Long idRelation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_courrier_source", nullable = false)
    private CourrierEntity courrierSource;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_courrier_cible", nullable = false)
    private CourrierEntity courrierCible;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_relation", nullable = false)
    private TypeRelationCourrier typeRelation;

    @Column(name = "id_utilisateur")
    private Long idUtilisateur;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    public CourrierRelationEntity() {
    }

    public Long getIdRelation() { return idRelation; }
    public void setIdRelation(Long idRelation) { this.idRelation = idRelation; }

    public CourrierEntity getCourrierSource() { return courrierSource; }
    public void setCourrierSource(CourrierEntity courrierSource) { this.courrierSource = courrierSource; }

    public CourrierEntity getCourrierCible() { return courrierCible; }
    public void setCourrierCible(CourrierEntity courrierCible) { this.courrierCible = courrierCible; }

    public TypeRelationCourrier getTypeRelation() { return typeRelation; }
    public void setTypeRelation(TypeRelationCourrier typeRelation) { this.typeRelation = typeRelation; }

    public Long getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Long idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
