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
@Table(name = "transferts_courrier")
public class TransfertCourrierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id", nullable = false)
    private CourrierEntity courrier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_source_id")
    private ServiceEntity serviceSource;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_cible_id", nullable = false)
    private ServiceEntity serviceCible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_cible_id", nullable = false)
    private UtilisateurEntity responsableCible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiateur_id", nullable = false)
    private UtilisateurEntity initiateur;

    @Column(nullable = false)
    private String statut = "EN_COURS";

    @Column(columnDefinition = "TEXT")
    private String observation;

    @Column(name = "motif_cloture", columnDefinition = "TEXT")
    private String motifCloture;

    @Column(name = "date_transfert", nullable = false)
    private LocalDateTime dateTransfert;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cloture_par_id")
    private UtilisateurEntity cloturePar;

    @Column(name = "commentaire_modification", columnDefinition = "TEXT")
    private String commentaireModification;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traite_par_id")
    private UtilisateurEntity traitePar;

    @Column(name = "date_modification_demandee")
    private LocalDateTime dateModificationDemandee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modification_demandee_par_id")
    private UtilisateurEntity modificationDemandeePar;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }
    public ServiceEntity getServiceSource() { return serviceSource; }
    public void setServiceSource(ServiceEntity serviceSource) { this.serviceSource = serviceSource; }
    public ServiceEntity getServiceCible() { return serviceCible; }
    public void setServiceCible(ServiceEntity serviceCible) { this.serviceCible = serviceCible; }
    public UtilisateurEntity getResponsableCible() { return responsableCible; }
    public void setResponsableCible(UtilisateurEntity responsableCible) { this.responsableCible = responsableCible; }
    public UtilisateurEntity getInitiateur() { return initiateur; }
    public void setInitiateur(UtilisateurEntity initiateur) { this.initiateur = initiateur; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public String getMotifCloture() { return motifCloture; }
    public void setMotifCloture(String motifCloture) { this.motifCloture = motifCloture; }
    public LocalDateTime getDateTransfert() { return dateTransfert; }
    public void setDateTransfert(LocalDateTime dateTransfert) { this.dateTransfert = dateTransfert; }
    public LocalDateTime getDateCloture() { return dateCloture; }
    public void setDateCloture(LocalDateTime dateCloture) { this.dateCloture = dateCloture; }
    public UtilisateurEntity getCloturePar() { return cloturePar; }
    public void setCloturePar(UtilisateurEntity cloturePar) { this.cloturePar = cloturePar; }
    public String getCommentaireModification() { return commentaireModification; }
    public void setCommentaireModification(String commentaireModification) { this.commentaireModification = commentaireModification; }
    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }
    public UtilisateurEntity getTraitePar() { return traitePar; }
    public void setTraitePar(UtilisateurEntity traitePar) { this.traitePar = traitePar; }
    public LocalDateTime getDateModificationDemandee() { return dateModificationDemandee; }
    public void setDateModificationDemandee(LocalDateTime dateModificationDemandee) { this.dateModificationDemandee = dateModificationDemandee; }
    public UtilisateurEntity getModificationDemandeePar() { return modificationDemandeePar; }
    public void setModificationDemandeePar(UtilisateurEntity modificationDemandeePar) { this.modificationDemandeePar = modificationDemandeePar; }
}
