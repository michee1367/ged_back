package com.mich.ged.domain.interfaces.out;
import java.util.Optional;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.dto.DocumentQuery;
import com.mich.ged.domain.dto.DocumentScope;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.UtilisateurModel;

public interface DocumentRepositoryPort {
    DocumentModel save(DocumentModel document);
    Optional<DocumentModel> findById(Long idDocument);    
    PagedResult<DocumentModel> findByDossierId(Long idDossier, int page, int perPage);
    PagedResult<DocumentModel> findByCourrierId(Long idCourrier, int page, int perPage);
    PagedResult<DocumentModel> findByCourrierIdAndType(Long idCourrier, String typeDocument, int page, int perPage);
    void deplacerAnnexes(Long idCourrierSource, String typeSource, Long idCourrierCible, String typeCible);
    PagedResult<DocumentModel> findByUser(UtilisateurModel utilisateur, int page, int perPage);
    long countParVisibilite(UtilisateurModel utilisateur);
    PagedResult<DocumentModel> findAll(DocumentScope scope, int page, int perPage);
    PagedResult<DocumentModel> rechercher(DocumentQuery query, DocumentScope scope);
    PagedResult<DocumentModel> aClasser(DocumentScope scope, int page, int perPage);
    long countAClasser(DocumentScope scope);

    
}
