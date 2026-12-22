package com.mich.ged.adapters.out.persistence.mappers;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.mich.ged.adapters.out.persistence.entities.ClassificationNodeEntity;
import com.mich.ged.adapters.out.persistence.entities.CommentaireEntity;
import com.mich.ged.adapters.out.persistence.entities.DocumentAuditEntity;
import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.entities.DocumentEntity;
import com.mich.ged.adapters.out.persistence.entities.DossierEntity;
import com.mich.ged.adapters.out.persistence.entities.HistoriqueTransmissionEntity;
import com.mich.ged.adapters.out.persistence.entities.NotificationEntity;
import com.mich.ged.adapters.out.persistence.entities.ReponseEntity;
import com.mich.ged.adapters.out.persistence.entities.ServiceEntity;
import com.mich.ged.adapters.out.persistence.entities.UtilisateurEntity;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.ClassificationNodeModel;
import com.mich.ged.domain.models.CommentaireModel;
import com.mich.ged.domain.models.DocumentAuditModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.DossierModel;
import com.mich.ged.domain.models.HistoriqueTransmissionModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ReponseModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.UtilisateurModel;

@Component
public class GenericMapper {

    // ==========================================
    // DOCUMENT
    // ==========================================
    public DocumentModel toDomain(DocumentEntity entity) {
        if (entity == null) return null;

        DocumentModel domain = new DocumentModel(
            entity.getId(),
            entity.getTitre(),
            entity.getCheminFichier(),
            entity.getDateAjout(),
            entity.getContentType(),
            toDomain(entity.getDossier()),
            entity.getCourrier() != null ? entity.getCourrier().getIdCourrier() : null,
            entity.getTypeDocument(),
            toDomain(entity.getClassificationNode()),
            entity.getOrigine(),
            entity.getStatutDocumentaire(),
            entity.getConfidentialite(),
            toDomain(entity.getAuteur()),
            toDomain(entity.getServiceProprietaire()),
            entity.getDescription(),
            entity.getMotsCles(),
            entity.getHashSha256(),
            entity.getDateVersement(),
            entity.getDateArchivage()
        );
        return domain;
    }

    public DocumentEntity toEntity(DocumentModel domain) {
        if (domain == null) return null;

        DocumentEntity entity = new DocumentEntity();
        entity.setId(domain.idDocument());
        entity.setTitre(domain.nomFichier());
        entity.setCheminFichier(domain.cheminStockage());
        entity.setDateAjout(domain.dateAjout());
        entity.setDossier(toEntity(domain.dossier()));
        if (domain.idCourrier() != null) {
            CourrierEntity courrier = new CourrierEntity();
            courrier.setIdCourrier(domain.idCourrier());
            entity.setCourrier(courrier);
        }
        entity.setTypeDocument(domain.typeDocument());
        entity.setClassificationNode(toEntity(domain.classification()));
        entity.setOrigine(domain.origine() != null ? domain.origine() : com.mich.ged.domain.models.OrigineDocument.INTERNE);
        entity.setStatutDocumentaire(domain.statutDocumentaire() != null ? domain.statutDocumentaire() : com.mich.ged.domain.models.StatutDocumentaire.A_CLASSER);
        entity.setConfidentialite(domain.confidentialite() != null ? domain.confidentialite() : com.mich.ged.domain.models.Confidentialite.INTERNE);
        entity.setAuteur(toEntity(domain.auteur()));
        entity.setServiceProprietaire(toEntity(domain.serviceProprietaire()));
        entity.setDescription(domain.description());
        entity.setMotsCles(domain.motsCles());
        entity.setHashSha256(domain.hashSha256());
        entity.setDateVersement(domain.dateVersement());
        entity.setDateArchivage(domain.dateArchivage());
        //entity.setTaille(domain.getTaille());
        return entity;
    }

    // ==========================================
    // CLASSIFICATION
    // ==========================================
    public ClassificationNodeModel toDomain(ClassificationNodeEntity entity) {
        if (entity == null) return null;
        return new ClassificationNodeModel(
            entity.getId(),
            entity.getParent() != null ? entity.getParent().getId() : null,
            entity.getCode(),
            entity.getLibelle(),
            entity.getType(),
            entity.getService() != null ? entity.getService().getIdService() : null,
            entity.getOrdre(),
            entity.getActif()
        );
    }

    public ClassificationNodeEntity toEntity(ClassificationNodeModel domain) {
        if (domain == null) return null;
        ClassificationNodeEntity entity = new ClassificationNodeEntity();
        entity.setId(domain.id());
        if (domain.idParent() != null) {
            ClassificationNodeEntity parent = new ClassificationNodeEntity();
            parent.setId(domain.idParent());
            entity.setParent(parent);
        }
        entity.setCode(domain.code());
        entity.setLibelle(domain.libelle());
        entity.setType(domain.type());
        if (domain.idService() != null) {
            ServiceEntity service = new ServiceEntity();
            service.setIdService(domain.idService());
            entity.setService(service);
        }
        entity.setOrdre(domain.ordre() != null ? domain.ordre() : 0);
        entity.setActif(domain.actif() != null ? domain.actif() : true);
        return entity;
    }

    // ==========================================
    // DOCUMENT AUDIT
    // ==========================================
    public DocumentAuditModel toDomain(DocumentAuditEntity entity) {
        if (entity == null) return null;
        return new DocumentAuditModel(
            entity.getId(),
            entity.getDocument() != null ? entity.getDocument().getId() : null,
            toDomain(entity.getActeur()),
            entity.getAction(),
            entity.getDetail(),
            entity.getDateAction()
        );
    }

    public DocumentAuditEntity toEntity(DocumentAuditModel domain) {
        if (domain == null) return null;
        DocumentAuditEntity entity = new DocumentAuditEntity();
        entity.setId(domain.id());
        if (domain.idDocument() != null) {
            DocumentEntity document = new DocumentEntity();
            document.setId(domain.idDocument());
            entity.setDocument(document);
        }
        entity.setActeur(toEntity(domain.acteur()));
        entity.setAction(domain.action());
        entity.setDetail(domain.detail());
        entity.setDateAction(domain.dateAction());
        return entity;
    }

    // ==========================================
    // SERVICE
    // ==========================================
    public ServiceModel toDomain(ServiceEntity entity) {
        if (entity == null) return null;

        ServiceModel domain = new ServiceModel(
            entity.getIdService(),
            entity.getNom(),
            entity.getCode(),
            entity.getTypeService(),
            entity.getParent() != null ? entity.getParent().getIdService() : null
        );
        return domain;
    }

    public ServiceEntity toEntity(ServiceModel domain) {
        if (domain == null) return null;

        ServiceEntity entity = new ServiceEntity();
        entity.setIdService(domain.idService());
        entity.setNom(domain.nom());
        entity.setCode(domain.code());
        entity.setTypeService(domain.typeService() != null ? domain.typeService() : com.mich.ged.domain.models.TypeService.SERVICE);
        entity.setParent(parentStub(domain.idParent()));

        return entity;
    }
    public ServiceEntity toEntity(ServiceModel domain, ServiceEntity entity) {
        if (domain == null) return null;

        if (entity == null) {
            entity = new ServiceEntity();
        }
        
        entity.setIdService(domain.idService());
        entity.setNom(domain.nom());
        entity.setCode(domain.code());
        entity.setTypeService(domain.typeService() != null ? domain.typeService() : com.mich.ged.domain.models.TypeService.SERVICE);
        entity.setParent(parentStub(domain.idParent()));

        return entity;
    }

    private ServiceEntity parentStub(Long idParent) {
        if (idParent == null) {
            return null;
        }
        ServiceEntity parent = new ServiceEntity();
        parent.setIdService(idParent);
        return parent;
    }

    // ==========================================
    // UTILISATEUR
    // ==========================================
    public UtilisateurModel toDomain(UtilisateurEntity entity) {
        if (entity == null) return null;

        UtilisateurModel domain = new UtilisateurModel(
            entity.getIdUtilisateur(),
            entity.getNom(),
            entity.getPostNom(),
            entity.getPrenom(),
            entity.getPhoneNumber(),
            entity.getEmail(),
            entity.getMotDePasse(),
            entity.getRoles(),
            entity.getActif(),
            toDomain(entity.getService())
        );

        return domain;
    }

    public UtilisateurEntity toEntity(UtilisateurModel domain) {
        
        if (domain == null) return null;

        UtilisateurEntity entity = new UtilisateurEntity();

        entity.setIdUtilisateur(domain.idUtilisateur());
        entity.setNom(domain.nom());
        entity.setPrenom(domain.prenom());
        entity.setPostNom(domain.postNom());
        entity.setEmail(domain.email());
        entity.setPhoneNumber(domain.phoneNumber());
        entity.setMotDePasse(domain.motDePasse());
        entity.setRoles(domain.roles());
        entity.setActif(domain.actif());
        entity.setService(toEntity(domain.service()));

        return entity;
        
    }

    public UtilisateurEntity toEntity(UtilisateurModel domain, UtilisateurEntity entity) {
        if (domain == null) return null;

        if (entity == null) {
            entity = new UtilisateurEntity();
        }

        entity.setIdUtilisateur(domain.idUtilisateur());
        entity.setNom(domain.nom());
        entity.setPrenom(domain.prenom());
        entity.setPostNom(domain.postNom());
        entity.setEmail(domain.email());
        entity.setPhoneNumber(domain.phoneNumber());
        entity.setMotDePasse(domain.motDePasse());
        entity.setRoles(domain.roles());
        entity.setActif(domain.actif());
        entity.setService(toEntity(domain.service()));

        return entity;
    }

    // ==========================================
    // HISTORIQUE TRANSMISSION
    // ==========================================
    public HistoriqueTransmissionModel toDomain(HistoriqueTransmissionEntity entity) {
        if (entity == null) return null;

        HistoriqueTransmissionModel domain = new HistoriqueTransmissionModel(
            entity.getId(),
            toDomain(entity.getDossier()),
            entity.getDateTransmission(),
            toDomain(entity.getExpediteurUser()),
            toDomain(entity.getDestinataireUser()),
            toDomain(entity.getServiceExpediteur()),
            toDomain(entity.getServiceDestinataire()),
            entity.getActionEffectuee(),
            entity.getCommentaire(),
            entity.getStatutApresAction()
        );

        return domain;
    }

    public HistoriqueTransmissionEntity toEntity(HistoriqueTransmissionModel domain) {
        if (domain == null) return null;

        HistoriqueTransmissionEntity entity = new HistoriqueTransmissionEntity();
        
        entity.setId(domain.idHistorique());
        entity.setDateTransmission(domain.dateHeureTransmission());
        entity.setCommentaire(domain.commentaire());
        entity.setDossier(toEntity(domain.dossier()));
        entity.setExpediteurUser(toEntity(domain.expediteur()));
        entity.setDestinataireUser(toEntity(domain.destinataire()));
        entity.setServiceExpediteur(toEntity(domain.serviceExpediteur()));
        entity.setServiceDestinataire(toEntity(domain.serviceDestinataire()));
        entity.setActionEffectuee(domain.actionEffectuee());
        entity.setStatutApresAction(domain.statutApresAction());

        return entity;
    }

    // ==========================================
    // NOTIFICATION
    // ==========================================
    public NotificationModel toDomain(NotificationEntity entity) {
        if (entity == null) return null;

        NotificationModel domain = new NotificationModel(
            entity.getIdNotification(),
            toDomain(entity.getDestinataire()),
            toDomain(entity.getServiceDestinataire()),
            entity.getMessage(),
            entity.getDateEnvoi(),
            entity.getLue()
        );
        return domain;
    }

    public NotificationEntity toEntity(NotificationModel domain) {
        if (domain == null) return null;

        NotificationEntity entity = new NotificationEntity();
        entity.setIdNotification(domain.idNotification());
        entity.setMessage(domain.message());
        entity.setLue(domain.lue());
        entity.setDateEnvoi(domain.dateEnvoi());
        entity.setDestinataire(toEntity(domain.utilisateur()));
        entity.setServiceDestinataire(toEntity(domain.service()));
        return entity;
    }

    // ==========================================
    // DOSSIER
    // ==========================================
    public DossierModel toDomain(DossierEntity entity) {
        if (entity == null) return null;

        DossierModel domain = new DossierModel(
            entity.getId(),
            entity.getNumero(),
            entity.getObjet(),
            entity.getDateReception(),
            entity.getEcheance(),
            entity.getPriorite(),
            entity.getStatut(),
            toDomain(entity.getAgentEnregistreur()),
            toDomain(entity.getServiceDestinataire()),
            null,
            null
            /*entity.getDocuments() != null? entity.getDocuments().stream()
                    .map(this::toDomain)
                    .collect(Collectors.toList()) : null,
            entity.getHistoriques() != null ? entity.getHistoriques().stream()
                    .map(this::toDomain)
                    .collect(Collectors.toList()) : null*/
        );

        return domain;
    }

    public DossierEntity toEntity(DossierModel domain) {
        if (domain == null) return null;

        DossierEntity entity = new DossierEntity();
        entity.setId(domain.idDossier());
        entity.setNumero(domain.numeroDossier());
        entity.setObjet(domain.objet());
        entity.setEcheance(domain.echeance());
        entity.setDateReception(domain.dateReception());
        entity.setPriorite(domain.priorite());
        entity.setStatut(domain.statutActuel());
        entity.setAgentEnregistreur(toEntity(domain.agentResponsable()));
        entity.setServiceDestinataire(toEntity(domain.serviceActuel()));

        /*if (domain.documents() != null) {
            domain.documents().forEach(docModel -> 
                entity.addDocument(toEntity(docModel))
            );
        }

        if (domain.historiques() != null) {
            domain.historiques().forEach(hModel -> {
                HistoriqueTransmissionEntity hEntity = toEntity(hModel);
                hEntity.setDossier(entity);
                entity.getHistoriques().add(hEntity);
            });
        }*/

        return entity;
    }
    public DossierEntity toEntity(DossierModel domain, DossierEntity entity) {
        if (domain == null) return null;

        entity.setId(domain.idDossier());
        entity.setNumero(domain.numeroDossier());
        entity.setObjet(domain.objet());
        entity.setEcheance(domain.echeance());
        entity.setDateReception(domain.dateReception());
        entity.setPriorite(domain.priorite());
        entity.setStatut(domain.statutActuel());
        entity.setAgentEnregistreur(toEntity(domain.agentResponsable()));
        entity.setServiceDestinataire(toEntity(domain.serviceActuel()));

        return entity;
    }

    public ReponseModel toDomain(ReponseEntity entity) {

        ReponseModel model = new ReponseModel(
            entity.getId(), 
            entity.getContenu(), 
            toDomain(entity.getDossier())
        );

        return model;
        
    }

    public ReponseEntity toEntity(ReponseModel model) {
        ReponseEntity entity = new ReponseEntity();

        entity.setId(model.idReponse());
        entity.setContenu(model.contenu());
        
        entity.setDossier(
            this.toEntity(model.dossier())
        );
        
        return entity;

    }

    public CommentaireModel toDomain(CommentaireEntity entity) {

        CommentaireModel newModel = new CommentaireModel(
            entity.getId(),
            entity.getContenu(),
            this.toDomain(entity.getDossier()),
            this.toDomain(entity.getContributeur())
        );

        return newModel;
    }

    public CommentaireEntity toEntity(CommentaireModel model) {
        
        CommentaireEntity entity = new CommentaireEntity();
        entity.setContenu(model.contenu());
        entity.setDossier(this.toEntity(model.dossier()));

        entity.setContributeur(
            this.toEntity(model.contributeur())
        );

        return entity;

    }

    public <E, D> PagedResult<D> withEntityPage(Page<E> entityPage, Function<E, D> mapper) {
        
        List<D> modelsList = entityPage.stream().map(
            mapper
        ).toList();

        PagedResult<D> result = new PagedResult<>(
            modelsList,
            entityPage.getNumber()+1,
            entityPage.getSize(),
            entityPage.getTotalElements(),
            entityPage.getTotalPages(),
            entityPage.isLast()
        );

        return result;
    }
    
}