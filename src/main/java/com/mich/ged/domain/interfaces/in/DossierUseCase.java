package com.mich.ged.domain.interfaces.in;

import java.time.LocalDate;

import org.springframework.core.io.Resource;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.CommentaireModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.DossierModel;
import com.mich.ged.domain.models.HistoriqueTransmissionModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.ReponseModel;
import com.mich.ged.domain.models.StatutDossier;

public interface DossierUseCase {
    
    PagedResult<DossierModel> tous(int page, int perPage);
    PagedResult<DossierModel> tousParUtilisateur(Long utilisateurId, int page, int perPage);
    PagedResult<DossierModel> tousParUtilisateur(String nomUtilisateur, int page, int perPage);
    PagedResult<DocumentModel> tousDocuments(Long idDossier, int page, int perPage);
    PagedResult<HistoriqueTransmissionModel> tousHistorique(Long idDossier, int page, int perPage);
    
    PagedResult<CommentaireModel> tousCommentaire(Long idDossier, int page, int perPage);
    ReponseModel reponse(Long idDossier);
    
    DossierModel un(Long id);

    Resource loadDocumentAsResource(Long idDocument);
    
    DossierModel commenter(Long idDossier, String contenu);
    DossierModel repondre(Long idDossier, String contenu);

    DossierModel modifier(Long idDossier, ModifierDossierCommand data);

    /**
     * RechercheDossierQuery
     */
    public record DossierQuery(
        int page,
        int parPage
    ) {
    }

    /**
     * 
     */
    public record ModifierDossierCommand(
        String numeroDossier, 
        String objet, 
        Priorite priorite, 
        @JsonAlias("status") StatutDossier statutActuel,
        LocalDate echeance
    ) {

    }


    
}
