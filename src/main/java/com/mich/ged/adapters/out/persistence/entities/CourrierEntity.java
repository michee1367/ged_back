package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;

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
@Table(name = "courriers")
public class CourrierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_courrier")
    private Long idCourrier;

    @Column(name = "numero_chrono", nullable = false, unique = true)
    private String numeroChrono;

    @Enumerated(EnumType.STRING)
    @Column(name = "sens", nullable = false)
    private SensCourrier sens;

    @Column(name = "objet", nullable = false)
    private String objet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_courrier_id", nullable = false)
    private TypeCourrierEntity typeCourrier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expediteur_id")
    private ContactEntity expediteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id")
    private ContactEntity destinataire;

    @Column(name = "date_courrier")
    private LocalDate dateCourrier;

    @Column(name = "date_arrivee", nullable = false)
    private LocalDateTime dateArrivee;

    @Column(name = "echeance")
    private LocalDate echeance;

    @Enumerated(EnumType.STRING)
    @Column(name = "priorite", nullable = false)
    private Priorite priorite = Priorite.NORMALE;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidentialite", nullable = false)
    private Confidentialite confidentialite = Confidentialite.INTERNE;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCourrier statut = StatutCourrier.ENREGISTRE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_traitant_id")
    private ServiceEntity serviceTraitant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_responsable_id")
    private UtilisateurEntity agentResponsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "createur_id")
    private UtilisateurEntity createur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classification_node_id")
    private ClassificationNodeEntity classification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_visiteur_externe")
    private UtilisateurEntity visiteurExterne;

    @Column(name = "reference_externe")
    private String referenceExterne;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "date_dernier_changement_statut")
    private LocalDateTime dateDernierChangementStatut;

    @Column(name = "derniere_relance_at")
    private LocalDateTime derniereRelanceAt;

    public CourrierEntity() {
    }

    public Long getIdCourrier() { return idCourrier; }
    public void setIdCourrier(Long idCourrier) { this.idCourrier = idCourrier; }

    public String getNumeroChrono() { return numeroChrono; }
    public void setNumeroChrono(String numeroChrono) { this.numeroChrono = numeroChrono; }

    public SensCourrier getSens() { return sens; }
    public void setSens(SensCourrier sens) { this.sens = sens; }

    public String getObjet() { return objet; }
    public void setObjet(String objet) { this.objet = objet; }

    public TypeCourrierEntity getTypeCourrier() { return typeCourrier; }
    public void setTypeCourrier(TypeCourrierEntity typeCourrier) { this.typeCourrier = typeCourrier; }

    public ContactEntity getExpediteur() { return expediteur; }
    public void setExpediteur(ContactEntity expediteur) { this.expediteur = expediteur; }

    public ContactEntity getDestinataire() { return destinataire; }
    public void setDestinataire(ContactEntity destinataire) { this.destinataire = destinataire; }

    public LocalDate getDateCourrier() { return dateCourrier; }
    public void setDateCourrier(LocalDate dateCourrier) { this.dateCourrier = dateCourrier; }

    public LocalDateTime getDateArrivee() { return dateArrivee; }
    public void setDateArrivee(LocalDateTime dateArrivee) { this.dateArrivee = dateArrivee; }

    public LocalDate getEcheance() { return echeance; }
    public void setEcheance(LocalDate echeance) { this.echeance = echeance; }

    public Priorite getPriorite() { return priorite; }
    public void setPriorite(Priorite priorite) { this.priorite = priorite; }

    public Confidentialite getConfidentialite() { return confidentialite; }
    public void setConfidentialite(Confidentialite confidentialite) { this.confidentialite = confidentialite; }

    public StatutCourrier getStatut() { return statut; }
    public void setStatut(StatutCourrier statut) { this.statut = statut; }

    public ServiceEntity getServiceTraitant() { return serviceTraitant; }
    public void setServiceTraitant(ServiceEntity serviceTraitant) { this.serviceTraitant = serviceTraitant; }

    public UtilisateurEntity getAgentResponsable() { return agentResponsable; }
    public void setAgentResponsable(UtilisateurEntity agentResponsable) { this.agentResponsable = agentResponsable; }

    public UtilisateurEntity getCreateur() { return createur; }
    public void setCreateur(UtilisateurEntity createur) { this.createur = createur; }

    public ClassificationNodeEntity getClassification() { return classification; }
    public void setClassification(ClassificationNodeEntity classification) { this.classification = classification; }

    public UtilisateurEntity getVisiteurExterne() { return visiteurExterne; }
    public void setVisiteurExterne(UtilisateurEntity visiteurExterne) { this.visiteurExterne = visiteurExterne; }

    public String getReferenceExterne() { return referenceExterne; }
    public void setReferenceExterne(String referenceExterne) { this.referenceExterne = referenceExterne; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }

    public LocalDateTime getDateDernierChangementStatut() { return dateDernierChangementStatut; }
    public void setDateDernierChangementStatut(LocalDateTime dateDernierChangementStatut) { this.dateDernierChangementStatut = dateDernierChangementStatut; }

    public LocalDateTime getDerniereRelanceAt() { return derniereRelanceAt; }
    public void setDerniereRelanceAt(LocalDateTime derniereRelanceAt) { this.derniereRelanceAt = derniereRelanceAt; }
}
