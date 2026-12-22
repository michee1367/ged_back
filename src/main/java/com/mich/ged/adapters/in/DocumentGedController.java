package com.mich.ged.adapters.in;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mich.ged.domain.dto.DocumentQuery;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererGedUseCase;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.DocumentAuditModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.OrigineDocument;
import com.mich.ged.domain.models.StatutDocumentaire;

@RestController
@RequestMapping("/documents")
public class DocumentGedController {

    private final GererGedUseCase gedUseCase;

    public DocumentGedController(GererGedUseCase gedUseCase) {
        this.gedUseCase = gedUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public PagedResult<DocumentModel> tous(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.lister(principal.getUsername(), page, perPage);
    }

    @GetMapping("/recherche")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public PagedResult<DocumentModel> rechercher(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) OrigineDocument origine,
            @RequestParam(required = false) StatutDocumentaire statut,
            @RequestParam(required = false) Confidentialite confidentialite,
            @RequestParam(required = false) Long idClassification,
            @RequestParam(required = false) Long idServiceProprietaire,
            @RequestParam(required = false) Long idCourrier,
            @RequestParam(required = false) Boolean nonClasse,
            @RequestParam(required = false) java.time.LocalDate dateDebut,
            @RequestParam(required = false) java.time.LocalDate dateFin,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.rechercher(new DocumentQuery(
            q, origine, statut, confidentialite, idClassification,
            idServiceProprietaire, idCourrier, nonClasse, dateDebut, dateFin, page, perPage
        ), principal.getUsername());
    }

    @GetMapping("/a-classer")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public PagedResult<DocumentModel> aClasser(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.aClasser(principal.getUsername(), page, perPage);
    }

    @GetMapping("/a-classer/count")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public long countAClasser(@AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.countAClasser(principal.getUsername());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public DocumentModel detail(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.detail(id, principal.getUsername());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_AJOUTER')")
    public ResponseEntity<DocumentModel> enregistrer(
            @RequestParam(value = "fichier", required = false) MultipartFile fichier,
            @RequestParam String titre,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String motsCles,
            @RequestParam(required = false) Confidentialite confidentialite,
            @RequestParam(required = false) Long idClassification,
            @RequestParam(required = false) String typeDocument,
            @AuthenticationPrincipal UserDetails principal) throws IOException {
        if (fichier == null || fichier.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est obligatoire.");
        }
        DocumentModel document = gedUseCase.enregistrer(new GererGedUseCase.EnregistrerDocumentCommand(
            titre,
            fichier.getOriginalFilename(),
            fichier.getContentType(),
            typeDocument,
            description,
            motsCles,
            confidentialite,
            idClassification,
            fichier.getBytes()
        ), principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public ResponseEntity<byte[]> telecharger(@PathVariable Long id,
                                              @AuthenticationPrincipal UserDetails principal) {
        DocumentModel document = gedUseCase.detail(id, principal.getUsername());
        byte[] contenu = gedUseCase.telecharger(id, principal.getUsername());
        String nom = document.nomFichier() != null ? document.nomFichier() : ("document-" + id);
        MediaType type = MediaType.APPLICATION_OCTET_STREAM;
        if (document.format() != null && !document.format().isBlank()) {
            try { type = MediaType.parseMediaType(document.format()); } catch (Exception ignored) { }
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nom + "\"")
            .contentType(type)
            .body(contenu);
    }

    @PutMapping("/{id}/metadata")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_MODIFIER')")
    public DocumentModel modifierMetadonnees(
            @PathVariable Long id,
            @RequestBody GererGedUseCase.ModifierMetadonneesCommand command,
            @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.modifierMetadonnees(id, command, principal.getUsername());
    }

    @PostMapping("/{id}/classer")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_MODIFIER')")
    public DocumentModel classer(
            @PathVariable Long id,
            @RequestBody ClasserRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.classer(id, request.idClassification(), principal.getUsername());
    }

    @PostMapping("/{id}/verser")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_VERSER')")
    public DocumentModel verser(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.verser(id, principal.getUsername());
    }

    @PostMapping("/{id}/archiver")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_ARCHIVER')")
    public DocumentModel archiver(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.archiver(id, principal.getUsername());
    }

    @GetMapping("/{id}/audit")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public List<DocumentAuditModel> audit(@PathVariable Long id,
                                          @AuthenticationPrincipal UserDetails principal) {
        return gedUseCase.audit(id, principal.getUsername());
    }

    public record ClasserRequest(Long idClassification) {
    }
}
