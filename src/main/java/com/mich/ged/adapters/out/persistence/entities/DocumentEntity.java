package com.mich.ged.adapters.out.persistence.entities;

import java.time.LocalDateTime;

import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.OrigineDocument;
import com.mich.ged.domain.models.StatutDocumentaire;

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
@Table(name = "documents")
public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false)
    private String cheminFichier;

    @Column(nullable = false)
    private LocalDateTime dateAjout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id")
    private DossierEntity dossier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courrier_id")
    private CourrierEntity courrier;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "taille")
    private Long taille;

    @Column(name = "type_document")
    private String typeDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classification_node_id")
    private ClassificationNodeEntity classificationNode;

    @Enumerated(EnumType.STRING)
    @Column(name = "origine", nullable = false, length = 30)
    private OrigineDocument origine = OrigineDocument.INTERNE;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_documentaire", nullable = false, length = 30)
    private StatutDocumentaire statutDocumentaire = StatutDocumentaire.A_CLASSER;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidentialite", nullable = false, length = 30)
    private Confidentialite confidentialite = Confidentialite.INTERNE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private UtilisateurEntity auteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_proprietaire_id")
    private ServiceEntity serviceProprietaire;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "mots_cles", length = 500)
    private String motsCles;

    @Column(name = "hash_sha256", length = 64)
    private String hashSha256;

    @Column(name = "date_versement")
    private LocalDateTime dateVersement;

    @Column(name = "date_archivage")
    private LocalDateTime dateArchivage;

    public DocumentEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String cheminFichier) { this.cheminFichier = cheminFichier; }
    public DossierEntity getDossier() { return dossier; }
    public void setDossier(DossierEntity dossier) { this.dossier = dossier; }
    public CourrierEntity getCourrier() { return courrier; }
    public void setCourrier(CourrierEntity courrier) { this.courrier = courrier; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getTaille() { return taille; }
    public void setTaille(Long taille) { this.taille = taille; }
    public String getTypeDocument() { return typeDocument; }
    public void setTypeDocument(String typeDocument) { this.typeDocument = typeDocument; }
    public LocalDateTime getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDateTime dateAjout) { this.dateAjout = dateAjout; }
    public ClassificationNodeEntity getClassificationNode() { return classificationNode; }
    public void setClassificationNode(ClassificationNodeEntity classificationNode) { this.classificationNode = classificationNode; }
    public OrigineDocument getOrigine() { return origine; }
    public void setOrigine(OrigineDocument origine) { this.origine = origine; }
    public StatutDocumentaire getStatutDocumentaire() { return statutDocumentaire; }
    public void setStatutDocumentaire(StatutDocumentaire statutDocumentaire) { this.statutDocumentaire = statutDocumentaire; }
    public Confidentialite getConfidentialite() { return confidentialite; }
    public void setConfidentialite(Confidentialite confidentialite) { this.confidentialite = confidentialite; }
    public UtilisateurEntity getAuteur() { return auteur; }
    public void setAuteur(UtilisateurEntity auteur) { this.auteur = auteur; }
    public ServiceEntity getServiceProprietaire() { return serviceProprietaire; }
    public void setServiceProprietaire(ServiceEntity serviceProprietaire) { this.serviceProprietaire = serviceProprietaire; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMotsCles() { return motsCles; }
    public void setMotsCles(String motsCles) { this.motsCles = motsCles; }
    public String getHashSha256() { return hashSha256; }
    public void setHashSha256(String hashSha256) { this.hashSha256 = hashSha256; }
    public LocalDateTime getDateVersement() { return dateVersement; }
    public void setDateVersement(LocalDateTime dateVersement) { this.dateVersement = dateVersement; }
    public LocalDateTime getDateArchivage() { return dateArchivage; }
    public void setDateArchivage(LocalDateTime dateArchivage) { this.dateArchivage = dateArchivage; }
}
