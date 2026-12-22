package com.mich.ged.application;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererGedUseCase;
import com.mich.ged.domain.interfaces.out.DocumentRepositoryPort;
import com.mich.ged.domain.models.DocumentModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CourrierDocumentService {

    private final DocumentRepositoryPort documentRepo;
    private final GererGedUseCase gedUseCase;

    public CourrierDocumentService(DocumentRepositoryPort documentRepo,
                                   GererGedUseCase gedUseCase) {
        this.documentRepo = documentRepo;
        this.gedUseCase = gedUseCase;
    }

    @Transactional
    public DocumentModel joindreDocument(Long idCourrier, String titre, String nomFichier,
                                         String contentType, String typeDocument,
                                         byte[] contenu, String nomUtilisateur) {
        return gedUseCase.enregistrerPourCourrier(
            idCourrier,
            new GererGedUseCase.EnregistrerDocumentCourrierCommand(
                titre, nomFichier, contentType, typeDocument, contenu
            ),
            nomUtilisateur
        );
    }

    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> listerDocuments(Long idCourrier, String typeDocument, int page, int perPage) {
        if (typeDocument != null && !typeDocument.isBlank()) {
            return documentRepo.findByCourrierIdAndType(idCourrier, typeDocument, page, perPage);
        }
        return documentRepo.findByCourrierId(idCourrier, page, perPage);
    }

    @Transactional
    public void deplacerAnnexesReponse(Long idCourrierEntrant, Long idCourrierSortant) {
        documentRepo.deplacerAnnexes(idCourrierEntrant, "ANNEXE_REPONSE", idCourrierSortant, "PIECE_JOINTE");
    }

    @Transactional(readOnly = true)
    public DocumentModel trouverDocument(Long idDocument) {
        return documentRepo.findById(idDocument)
            .orElseThrow(() -> new EntityNotFoundException("Document introuvable"));
    }

    @Transactional(readOnly = true)
    public Resource chargerDocumentResource(Long idDocument) {
        DocumentModel doc = documentRepo.findById(idDocument)
            .orElseThrow(() -> new EntityNotFoundException("Document introuvable"));
        try {
            Path path = Paths.get(doc.cheminStockage());
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new RuntimeException("Fichier inaccessible");
        } catch (MalformedURLException e) {
            throw new RuntimeException("Erreur de chargement du fichier", e);
        }
    }
}
