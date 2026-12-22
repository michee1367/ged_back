package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.dto.DocumentQuery;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.ClassificationNodeModel;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.DocumentAuditModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.TypeClassification;

public interface GererGedUseCase {

    PagedResult<DocumentModel> lister(String nomUtilisateur, int page, int perPage);

    PagedResult<DocumentModel> rechercher(DocumentQuery query, String nomUtilisateur);

    PagedResult<DocumentModel> aClasser(String nomUtilisateur, int page, int perPage);

    long countAClasser(String nomUtilisateur);

    DocumentModel detail(Long idDocument, String nomUtilisateur);

    byte[] telecharger(Long idDocument, String nomUtilisateur);

    DocumentModel enregistrer(EnregistrerDocumentCommand command, String nomUtilisateur);

    DocumentModel enregistrerPourCourrier(Long idCourrier, EnregistrerDocumentCourrierCommand command, String nomUtilisateur);

    DocumentModel modifierMetadonnees(Long idDocument, ModifierMetadonneesCommand command, String nomUtilisateur);

    DocumentModel classer(Long idDocument, Long idClassification, String nomUtilisateur);

    DocumentModel verser(Long idDocument, String nomUtilisateur);

    DocumentModel archiver(Long idDocument, String nomUtilisateur);

    List<DocumentAuditModel> audit(Long idDocument, String nomUtilisateur);

    SuggestionClassement suggestionClassement(Long idCourrier, String nomUtilisateur);

    VersementCourrierResult verserCourrier(Long idCourrier, VerserCourrierCommand command, String nomUtilisateur);

    List<ClassificationNodeModel> classifications();

    ClassificationNodeModel creerClassification(CreerClassificationCommand command);

    ClassificationNodeModel modifierClassification(Long id, ModifierClassificationCommand command);

    ClassificationNodeModel deplacerClassification(Long id, DeplacerClassificationCommand command);

    ClassificationNodeModel desactiverClassification(Long id);

    record EnregistrerDocumentCommand(
        String titre,
        String nomFichier,
        String contentType,
        String typeDocument,
        String description,
        String motsCles,
        Confidentialite confidentialite,
        Long idClassification,
        byte[] contenu
    ) {
    }

    record EnregistrerDocumentCourrierCommand(
        String titre,
        String nomFichier,
        String contentType,
        String typeDocument,
        byte[] contenu
    ) {
    }

    record ModifierMetadonneesCommand(
        String titre,
        String description,
        String motsCles,
        Confidentialite confidentialite,
        String typeDocument
    ) {
    }

    record CreerClassificationCommand(
        Long idParent,
        String code,
        String libelle,
        TypeClassification type,
        Long idService,
        Integer ordre
    ) {
    }

    record ModifierClassificationCommand(
        String code,
        String libelle,
        TypeClassification type,
        Long idService,
        Integer ordre,
        Boolean actif
    ) {
    }

    record DeplacerClassificationCommand(Long idParent) {
    }

    record VerserCourrierCommand(
        Long idClassification,
        List<Long> documentIds,
        Boolean inclureReponse,
        Boolean inclureAR,
        Boolean inclureAnnexes
    ) {
    }

    record SuggestionClassement(
        Long idClassification,
        String libelle,
        String chemin,
        String motif
    ) {
    }

    record VersementCourrierResult(
        Long idCourrier,
        Long idClassification,
        int nbDocumentsVerses,
        List<Long> documentIds
    ) {
    }
}
