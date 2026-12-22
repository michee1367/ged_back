package com.mich.ged.adapters.out.persistence.mappers;

import org.springframework.stereotype.Component;

import com.mich.ged.adapters.out.persistence.entities.ContactEntity;
import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.entities.JournalAuditEntity;
import com.mich.ged.adapters.out.persistence.entities.TypeCourrierEntity;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.TypeCourrierModel;

@Component
public class CourrierMapper {

    private final GenericMapper genericMapper;

    public CourrierMapper(GenericMapper genericMapper) {
        this.genericMapper = genericMapper;
    }

    // ==========================================
    // TYPE COURRIER
    // ==========================================
    public TypeCourrierModel toDomain(TypeCourrierEntity entity) {
        if (entity == null) return null;
        return new TypeCourrierModel(
            entity.getIdTypeCourrier(),
            entity.getLibelle(),
            entity.getCode(),
            entity.getSens(),
            entity.getDelaiTraitementJours(),
            entity.getActif()
        );
    }

    public TypeCourrierEntity toEntity(TypeCourrierModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new TypeCourrierEntity());
    }

    public TypeCourrierEntity toEntity(TypeCourrierModel domain, TypeCourrierEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new TypeCourrierEntity();

        entity.setIdTypeCourrier(domain.idTypeCourrier());
        entity.setLibelle(domain.libelle());
        entity.setCode(domain.code());
        entity.setSens(domain.sens());
        entity.setDelaiTraitementJours(domain.delaiTraitementJours());
        entity.setActif(domain.actif() != null ? domain.actif() : Boolean.TRUE);
        return entity;
    }

    // ==========================================
    // CONTACT
    // ==========================================
    public ContactModel toDomain(ContactEntity entity) {
        if (entity == null) return null;
        return new ContactModel(
            entity.getIdContact(),
            entity.getNom(),
            entity.getPrenom(),
            entity.getOrganisation(),
            entity.getEmail(),
            entity.getTelephone(),
            entity.getAdresse(),
            entity.getTypeContact(),
            entity.getActif()
        );
    }

    public ContactEntity toEntity(ContactModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new ContactEntity());
    }

    public ContactEntity toEntity(ContactModel domain, ContactEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new ContactEntity();

        entity.setIdContact(domain.idContact());
        entity.setNom(domain.nom());
        entity.setPrenom(domain.prenom());
        entity.setOrganisation(domain.organisation());
        entity.setEmail(domain.email());
        entity.setTelephone(domain.telephone());
        entity.setAdresse(domain.adresse());
        entity.setTypeContact(domain.typeContact());
        entity.setActif(domain.actif() != null ? domain.actif() : Boolean.TRUE);
        return entity;
    }

    // ==========================================
    // COURRIER
    // ==========================================
    public CourrierModel toDomain(CourrierEntity entity) {
        if (entity == null) return null;

        return new CourrierModel(
            entity.getIdCourrier(),
            entity.getNumeroChrono(),
            entity.getSens(),
            entity.getObjet(),
            toDomain(entity.getTypeCourrier()),
            toDomain(entity.getExpediteur()),
            toDomain(entity.getDestinataire()),
            entity.getDateCourrier(),
            entity.getDateArrivee(),
            entity.getEcheance(),
            entity.getPriorite(),
            entity.getConfidentialite(),
            entity.getStatut(),
            genericMapper.toDomain(entity.getServiceTraitant()),
            genericMapper.toDomain(entity.getAgentResponsable()),
            genericMapper.toDomain(entity.getCreateur()),
            genericMapper.toDomain(entity.getClassification()),
            entity.getReferenceExterne(),
            entity.getDateCreation(),
            entity.getDateModification(),
            entity.getDateDernierChangementStatut(),
            entity.getDerniereRelanceAt(),
            genericMapper.toDomain(entity.getVisiteurExterne())
        );
    }

    public CourrierEntity toEntity(CourrierModel domain) {
        if (domain == null) return null;
        return toEntity(domain, new CourrierEntity());
    }

    public CourrierEntity toEntity(CourrierModel domain, CourrierEntity entity) {
        if (domain == null) return null;
        if (entity == null) entity = new CourrierEntity();

        entity.setIdCourrier(domain.idCourrier());
        entity.setNumeroChrono(domain.numeroChrono());
        entity.setSens(domain.sens());
        entity.setObjet(domain.objet());
        entity.setTypeCourrier(toEntity(domain.typeCourrier()));
        entity.setExpediteur(toEntity(domain.expediteur()));
        entity.setDestinataire(toEntity(domain.destinataire()));
        entity.setDateCourrier(domain.dateCourrier());
        entity.setDateArrivee(domain.dateArrivee());
        entity.setEcheance(domain.echeance());
        entity.setPriorite(domain.priorite());
        entity.setConfidentialite(domain.confidentialite());
        entity.setStatut(domain.statut());
        entity.setServiceTraitant(genericMapper.toEntity(domain.serviceTraitant()));
        entity.setAgentResponsable(genericMapper.toEntity(domain.agentResponsable()));
        entity.setCreateur(genericMapper.toEntity(domain.createur() != null ? domain.createur() : domain.agentResponsable()));
        entity.setClassification(genericMapper.toEntity(domain.classification()));
        entity.setReferenceExterne(domain.referenceExterne());
        entity.setDateCreation(domain.dateCreation());
        entity.setDateModification(domain.dateModification());
        entity.setDateDernierChangementStatut(domain.dateDernierChangementStatut() != null ? domain.dateDernierChangementStatut() : domain.dateModification());
        entity.setDerniereRelanceAt(domain.derniereRelanceAt());
        entity.setVisiteurExterne(genericMapper.toEntity(domain.visiteurExterne()));
        return entity;
    }

    // ==========================================
    // JOURNAL AUDIT
    // ==========================================
    public JournalAuditModel toDomain(JournalAuditEntity entity) {
        if (entity == null) return null;
        return new JournalAuditModel(
            entity.getIdJournal(),
            entity.getIdUtilisateur(),
            entity.getAction(),
            entity.getEntite(),
            entity.getIdEntite(),
            entity.getDetails(),
            entity.getDateAction()
        );
    }

    public JournalAuditEntity toEntity(JournalAuditModel domain) {
        if (domain == null) return null;

        JournalAuditEntity entity = new JournalAuditEntity();
        entity.setIdJournal(domain.idJournal());
        entity.setIdUtilisateur(domain.idUtilisateur());
        entity.setAction(domain.action());
        entity.setEntite(domain.entite());
        entity.setIdEntite(domain.idEntite());
        entity.setDetails(domain.details());
        entity.setDateAction(domain.dateAction());
        return entity;
    }
}
