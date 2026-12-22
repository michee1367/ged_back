package com.mich.ged.adapters.out.persistence.mappers;

import org.springframework.stereotype.Component;

import com.mich.ged.adapters.out.persistence.entities.AccuseReceptionEntity;
import com.mich.ged.adapters.out.persistence.entities.AvisEntity;
import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.entities.ProjetReponseEntity;
import com.mich.ged.adapters.out.persistence.entities.UtilisateurEntity;
import com.mich.ged.adapters.out.persistence.entities.VersionReponseEntity;
import com.mich.ged.adapters.out.persistence.entities.VisaEntity;
import com.mich.ged.domain.models.AccuseReceptionModel;
import com.mich.ged.domain.models.AvisModel;
import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.VersionReponseModel;
import com.mich.ged.domain.models.VisaModel;

@Component
public class CourrierWorkflowMapper {

    private final CourrierMapper courrierMapper;
    private final GenericMapper genericMapper;

    public CourrierWorkflowMapper(CourrierMapper courrierMapper, GenericMapper genericMapper) {
        this.courrierMapper = courrierMapper;
        this.genericMapper = genericMapper;
    }

    // ==========================================
    // AVIS
    // ==========================================
    public AvisModel toDomain(AvisEntity entity) {
        if (entity == null) return null;
        return new AvisModel(
            entity.getIdAvis(),
            courrierMapper.toDomain(entity.getCourrier()),
            genericMapper.toDomain(entity.getDemandeur()),
            genericMapper.toDomain(entity.getDestinataire()),
            entity.getInstruction(),
            entity.getReponse(),
            entity.getDateDemande(),
            entity.getDateReponse(),
            entity.getStatut()
        );
    }

    public AvisEntity toEntity(AvisModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new AvisEntity());
    }

    public AvisEntity toEntity(AvisModel domain, AvisEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new AvisEntity();

        entity.setIdAvis(domain.idAvis());
        entity.setCourrier(courrierRef(domain.courrier() != null ? domain.courrier().idCourrier() : null));
        entity.setDemandeur(utilisateurRef(domain.demandeur() != null ? domain.demandeur().idUtilisateur() : null));
        entity.setDestinataire(utilisateurRef(domain.destinataire() != null ? domain.destinataire().idUtilisateur() : null));
        entity.setInstruction(domain.instruction());
        entity.setReponse(domain.reponse());
        entity.setDateDemande(domain.dateDemande());
        entity.setDateReponse(domain.dateReponse());
        entity.setStatut(domain.statut());
        return entity;
    }

    // ==========================================
    // VISA
    // ==========================================
    public VisaModel toDomain(VisaEntity entity) {
        if (entity == null) return null;
        return new VisaModel(
            entity.getIdVisa(),
            courrierMapper.toDomain(entity.getCourrier()),
            genericMapper.toDomain(entity.getSignataire()),
            entity.getOrdre(),
            entity.getStatut(),
            entity.getCommentaire(),
            entity.getDateVisa()
        );
    }

    public VisaEntity toEntity(VisaModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new VisaEntity());
    }

    public VisaEntity toEntity(VisaModel domain, VisaEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new VisaEntity();

        entity.setIdVisa(domain.idVisa());
        entity.setCourrier(courrierRef(domain.courrier() != null ? domain.courrier().idCourrier() : null));
        entity.setSignataire(utilisateurRef(domain.signataire() != null ? domain.signataire().idUtilisateur() : null));
        entity.setOrdre(domain.ordre() != null ? domain.ordre() : 1);
        entity.setStatut(domain.statut());
        entity.setCommentaire(domain.commentaire());
        entity.setDateVisa(domain.dateVisa());
        return entity;
    }

    // ==========================================
    // ACCUSE RECEPTION
    // ==========================================
    public AccuseReceptionModel toDomain(AccuseReceptionEntity entity) {
        if (entity == null) return null;
        return new AccuseReceptionModel(
            entity.getIdAccuse(),
            courrierMapper.toDomain(entity.getCourrier()),
            entity.getNumero(),
            entity.getDateGeneration(),
            genericMapper.toDomain(entity.getGenerePar()),
            entity.getDestinataireExterne(),
            entity.getEnvoye()
        );
    }

    public AccuseReceptionEntity toEntity(AccuseReceptionModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new AccuseReceptionEntity());
    }

    public AccuseReceptionEntity toEntity(AccuseReceptionModel domain, AccuseReceptionEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new AccuseReceptionEntity();

        entity.setIdAccuse(domain.idAccuse());
        entity.setCourrier(courrierRef(domain.courrier() != null ? domain.courrier().idCourrier() : null));
        entity.setNumero(domain.numero());
        entity.setDateGeneration(domain.dateGeneration());
        entity.setGenerePar(utilisateurRef(domain.generePar() != null ? domain.generePar().idUtilisateur() : null));
        entity.setDestinataireExterne(domain.destinataireExterne());
        entity.setEnvoye(domain.envoye() != null ? domain.envoye() : Boolean.FALSE);
        return entity;
    }

    // ==========================================
    // PROJET REPONSE
    // ==========================================
    public ProjetReponseModel toDomain(ProjetReponseEntity entity) {
        if (entity == null) return null;
        return new ProjetReponseModel(
            entity.getIdProjetReponse(),
            courrierMapper.toDomain(entity.getCourrier()),
            entity.getContenuHtml(),
            entity.getContenuTexte(),
            entity.getStatut(),
            genericMapper.toDomain(entity.getAuteur()),
            entity.getVersionCourante(),
            entity.getDateCreation(),
            entity.getDateModification()
        );
    }

    public ProjetReponseEntity toEntity(ProjetReponseModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new ProjetReponseEntity());
    }

    public ProjetReponseEntity toEntity(ProjetReponseModel domain, ProjetReponseEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new ProjetReponseEntity();

        entity.setIdProjetReponse(domain.idProjetReponse());
        entity.setCourrier(courrierRef(domain.courrier() != null ? domain.courrier().idCourrier() : null));
        entity.setContenuHtml(domain.contenuHtml());
        entity.setContenuTexte(domain.contenuTexte());
        entity.setStatut(domain.statut());
        entity.setAuteur(utilisateurRef(domain.auteur() != null ? domain.auteur().idUtilisateur() : null));
        entity.setVersionCourante(domain.versionCourante() != null ? domain.versionCourante() : 0);
        entity.setDateCreation(domain.dateCreation());
        entity.setDateModification(domain.dateModification());
        return entity;
    }

    // ==========================================
    // VERSION REPONSE
    // ==========================================
    public VersionReponseModel toDomain(VersionReponseEntity entity) {
        if (entity == null) return null;
        return new VersionReponseModel(
            entity.getIdVersion(),
            entity.getProjetReponse() != null ? entity.getProjetReponse().getIdProjetReponse() : null,
            entity.getNumeroVersion(),
            entity.getContenuHtml(),
            entity.getContenuTexte(),
            genericMapper.toDomain(entity.getAuteur()),
            entity.getDateVersion()
        );
    }

    public VersionReponseEntity toEntity(VersionReponseModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new VersionReponseEntity());
    }

    public VersionReponseEntity toEntity(VersionReponseModel domain, VersionReponseEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new VersionReponseEntity();

        entity.setIdVersion(domain.idVersion());
        entity.setProjetReponse(projetReponseRef(domain.idProjetReponse()));
        entity.setNumeroVersion(domain.numeroVersion());
        entity.setContenuHtml(domain.contenuHtml());
        entity.setContenuTexte(domain.contenuTexte());
        entity.setAuteur(utilisateurRef(domain.auteur() != null ? domain.auteur().idUtilisateur() : null));
        entity.setDateVersion(domain.dateVersion());
        return entity;
    }

    // ==========================================
    // REFERENCES
    // ==========================================
    private CourrierEntity courrierRef(Long id) {
        if (id == null) return null;
        CourrierEntity entity = new CourrierEntity();
        entity.setIdCourrier(id);
        return entity;
    }

    private UtilisateurEntity utilisateurRef(Long id) {
        if (id == null) return null;
        UtilisateurEntity entity = new UtilisateurEntity();
        entity.setIdUtilisateur(id);
        return entity;
    }

    private ProjetReponseEntity projetReponseRef(Long id) {
        if (id == null) return null;
        ProjetReponseEntity entity = new ProjetReponseEntity();
        entity.setIdProjetReponse(id);
        return entity;
    }
}
