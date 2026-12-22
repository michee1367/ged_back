package com.mich.ged.adapters.out.persistence.mappers;

import org.springframework.stereotype.Component;

import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.entities.TransfertCourrierEntity;
import com.mich.ged.domain.models.TransfertCourrierModel;

@Component
public class TransfertCourrierMapper {
    private final GenericMapper genericMapper;

    public TransfertCourrierMapper(GenericMapper genericMapper) {
        this.genericMapper = genericMapper;
    }

    public TransfertCourrierModel toDomain(TransfertCourrierEntity e) {
        if (e == null) return null;
        return new TransfertCourrierModel(
            e.getId(),
            e.getCourrier() != null ? e.getCourrier().getIdCourrier() : null,
            genericMapper.toDomain(e.getServiceSource()),
            genericMapper.toDomain(e.getServiceCible()),
            genericMapper.toDomain(e.getResponsableCible()),
            genericMapper.toDomain(e.getInitiateur()),
            e.getStatut(),
            e.getObservation(),
            e.getMotifCloture(),
            e.getDateTransfert(),
            e.getDateCloture(),
            genericMapper.toDomain(e.getCloturePar()),
            e.getCommentaireModification(),
            e.getDateTraitement(),
            genericMapper.toDomain(e.getTraitePar()),
            e.getDateModificationDemandee(),
            genericMapper.toDomain(e.getModificationDemandeePar())
        );
    }

    public TransfertCourrierEntity toEntity(TransfertCourrierModel d) {
        if (d == null) return null;
        TransfertCourrierEntity e = new TransfertCourrierEntity();
        e.setId(d.id());
        if (d.idCourrier() != null) {
            CourrierEntity c = new CourrierEntity();
            c.setIdCourrier(d.idCourrier());
            e.setCourrier(c);
        }
        e.setServiceSource(genericMapper.toEntity(d.serviceSource()));
        e.setServiceCible(genericMapper.toEntity(d.serviceCible()));
        e.setResponsableCible(genericMapper.toEntity(d.responsableCible()));
        e.setInitiateur(genericMapper.toEntity(d.initiateur()));
        e.setStatut(d.statut() != null ? d.statut() : "EN_COURS");
        e.setObservation(d.observation());
        e.setMotifCloture(d.motifCloture());
        e.setDateTransfert(d.dateTransfert());
        e.setDateCloture(d.dateCloture());
        e.setCloturePar(genericMapper.toEntity(d.cloturePar()));
        e.setCommentaireModification(d.commentaireModification());
        e.setDateTraitement(d.dateTraitement());
        e.setTraitePar(genericMapper.toEntity(d.traitePar()));
        e.setDateModificationDemandee(d.dateModificationDemandee());
        e.setModificationDemandeePar(genericMapper.toEntity(d.modificationDemandeePar()));
        return e;
    }
}
