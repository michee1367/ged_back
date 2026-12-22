package com.mich.ged.adapters.in;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.mich.ged.application.CourrierDocumentService;
import com.mich.ged.application.CourrierSecurityService;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.EnvoyerCloturerCourrierUseCase;
import com.mich.ged.domain.interfaces.in.GenererCourrierSortantUseCase;
import com.mich.ged.domain.interfaces.in.GererAccuseReceptionUseCase;
import com.mich.ged.domain.interfaces.in.GererGedUseCase;
import com.mich.ged.domain.interfaces.in.GererAvisUseCase;
import com.mich.ged.domain.interfaces.in.GererProjetReponseUseCase;
import com.mich.ged.domain.interfaces.in.GererVisaUseCase;
import com.mich.ged.domain.interfaces.in.TraiterCourrierUseCase;
import com.mich.ged.domain.interfaces.in.TransmettreCourrierUseCase;
import com.mich.ged.domain.interfaces.in.ValiderCourrierUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRelationRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.models.AccuseReceptionModel;
import com.mich.ged.domain.models.AvisModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.CourrierRelationModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.VersionReponseModel;
import com.mich.ged.domain.models.VisaModel;

@RestController
public class CourrierWorkflowController {

    private final ValiderCourrierUseCase validerUseCase;
    private final TraiterCourrierUseCase traiterUseCase;
    private final GererAvisUseCase avisUseCase;
    private final GererVisaUseCase visaUseCase;
    private final GererAccuseReceptionUseCase arUseCase;
    private final GererProjetReponseUseCase projetUseCase;
    private final EnvoyerCloturerCourrierUseCase envoyerCloturerUseCase;
    private final GenererCourrierSortantUseCase genererSortantUseCase;
    private final CourrierDocumentService documentService;
    private final GererGedUseCase gedUseCase;
    private final CourrierRelationRepositoryPort relationRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final JournalAuditPort journalAuditPort;
    private final TransmettreCourrierUseCase transmettreUseCase;
    private final CourrierSecurityService securityService;

    public CourrierWorkflowController(
        ValiderCourrierUseCase validerUseCase,
        TraiterCourrierUseCase traiterUseCase,
        GererAvisUseCase avisUseCase,
        GererVisaUseCase visaUseCase,
        GererAccuseReceptionUseCase arUseCase,
        GererProjetReponseUseCase projetUseCase,
        EnvoyerCloturerCourrierUseCase envoyerCloturerUseCase,
        GenererCourrierSortantUseCase genererSortantUseCase,
        CourrierDocumentService documentService,
        GererGedUseCase gedUseCase,
        CourrierRelationRepositoryPort relationRepo,
        CourrierRepositoryPort courrierRepo,
        JournalAuditPort journalAuditPort,
        TransmettreCourrierUseCase transmettreUseCase,
        CourrierSecurityService securityService
    ) {
        this.validerUseCase = validerUseCase;
        this.traiterUseCase = traiterUseCase;
        this.avisUseCase = avisUseCase;
        this.visaUseCase = visaUseCase;
        this.arUseCase = arUseCase;
        this.projetUseCase = projetUseCase;
        this.envoyerCloturerUseCase = envoyerCloturerUseCase;
        this.genererSortantUseCase = genererSortantUseCase;
        this.documentService = documentService;
        this.gedUseCase = gedUseCase;
        this.relationRepo = relationRepo;
        this.courrierRepo = courrierRepo;
        this.journalAuditPort = journalAuditPort;
        this.transmettreUseCase = transmettreUseCase;
        this.securityService = securityService;
    }

    // --- Validation ---
    @PostMapping("/courriers/{id}/valider")
    @PreAuthorize("hasAuthority('PERM_COURRIER_VALIDER')")
    public CourrierModel valider(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return validerUseCase.valider(id, principal.getUsername());
    }

    @PostMapping("/courriers/{id}/rejeter")
    @PreAuthorize("hasAuthority('PERM_COURRIER_REJETER')")
    public CourrierModel rejeter(@PathVariable Long id,
                                 @RequestBody(required = false) RejetCommand command,
                                 @AuthenticationPrincipal UserDetails principal) {
        String motif = command != null ? command.motif() : null;
        return validerUseCase.rejeter(id, motif, principal.getUsername());
    }

    // --- Traitement ---
    @PostMapping("/courriers/{id}/traiter")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public CourrierModel traiter(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return traiterUseCase.traiter(id, principal.getUsername());
    }

    @PostMapping("/courriers/{id}/classer")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public CourrierModel classer(@PathVariable Long id,
                                 @RequestBody ClassementCommand command,
                                 @AuthenticationPrincipal UserDetails principal) {
        return traiterUseCase.classer(id, command.idClassification(), principal.getUsername());
    }

    @PostMapping("/courriers/{id}/statut")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public CourrierModel changerStatut(@PathVariable Long id,
                                       @RequestBody StatutCommand command,
                                       @AuthenticationPrincipal UserDetails principal) {
        return traiterUseCase.changerStatut(id, command.statut(), principal.getUsername());
    }

    // --- Envoi & Clôture ---
    @PostMapping("/courriers/{id}/envoyer")
    @PreAuthorize("hasAuthority('PERM_COURRIER_ENVOYER')")
    public CourrierModel envoyer(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return envoyerCloturerUseCase.envoyer(id, principal.getUsername());
    }

    @PostMapping("/courriers/{id}/cloturer")
    @PreAuthorize("hasAuthority('PERM_COURRIER_CLOTURER')")
    public CourrierModel cloturer(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return envoyerCloturerUseCase.cloturer(id, principal.getUsername());
    }

    // --- Transferts ---
    @PostMapping("/courriers/{id}/transferts")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public com.mich.ged.domain.models.TransfertCourrierModel transmettre(@PathVariable Long id,
                                     @RequestBody TransfertCommand cmd,
                                     @AuthenticationPrincipal UserDetails principal) {
        return transmettreUseCase.transmettre(id, cmd.idServiceCible(), cmd.idResponsableCible(), cmd.observation(), principal.getUsername());
    }

    @GetMapping("/courriers/{id}/transferts")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<com.mich.ged.domain.models.TransfertCourrierModel> listerTransferts(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        return transmettreUseCase.listerParCourrier(id, principal.getUsername());
    }

    @PostMapping("/transferts/{idTransfert}/traiter")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public com.mich.ged.domain.models.TransfertCourrierModel marquerTransfertTraite(@PathVariable Long idTransfert,
                                         @AuthenticationPrincipal UserDetails principal) {
        return transmettreUseCase.marquerTraite(idTransfert, principal.getUsername());
    }

    @PostMapping("/transferts/{idTransfert}/demander-modification")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public com.mich.ged.domain.models.TransfertCourrierModel demanderModificationTransfert(@PathVariable Long idTransfert,
                                         @RequestBody DemandeModificationTransfertCommand cmd,
                                         @AuthenticationPrincipal UserDetails principal) {
        return transmettreUseCase.demanderModification(idTransfert, cmd.commentaire(), principal.getUsername());
    }

    @PostMapping("/transferts/{idTransfert}/clore")
    @PreAuthorize("hasAuthority('PERM_COURRIER_TRAITER')")
    public com.mich.ged.domain.models.TransfertCourrierModel cloreTransfert(@PathVariable Long idTransfert,
                                         @RequestBody(required = false) ClotureTransfertCommand cmd,
                                         @AuthenticationPrincipal UserDetails principal) {
        return transmettreUseCase.clore(idTransfert, cmd != null ? cmd.motif() : null, principal.getUsername());
    }

    // --- Avis ---
    @PostMapping("/courriers/{id}/avis")
    @PreAuthorize("hasAuthority('PERM_AVIS_DEMANDER')")
    public AvisModel demanderAvis(@PathVariable Long id,
                                  @RequestBody DemandeAvisCommand cmd,
                                  @AuthenticationPrincipal UserDetails principal) {
        return avisUseCase.demander(id, cmd.idDestinataire(), cmd.instruction(), principal.getUsername());
    }

    @GetMapping("/courriers/{id}/avis")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<AvisModel> listerAvis(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return avisUseCase.listerParCourrier(id);
    }

    @PostMapping("/avis/{idAvis}/repondre")
    @PreAuthorize("hasAuthority('PERM_AVIS_REPONDRE')")
    public AvisModel repondreAvis(@PathVariable Long idAvis,
                                  @RequestBody ReponseAvisCommand cmd,
                                  @AuthenticationPrincipal UserDetails principal) {
        return avisUseCase.repondre(idAvis, cmd.reponse(), principal.getUsername());
    }

    // --- Visas ---
    @PostMapping("/courriers/{id}/visas")
    @PreAuthorize("hasAuthority('PERM_VISA_DEMANDER')")
    public List<VisaModel> demanderVisas(@PathVariable Long id,
                                         @RequestBody DemandeVisaCommand cmd,
                                         @AuthenticationPrincipal UserDetails principal) {
        return visaUseCase.demander(id, cmd.idSignataires(), principal.getUsername());
    }

    @GetMapping("/courriers/{id}/visas")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<VisaModel> listerVisas(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return visaUseCase.listerParCourrier(id);
    }

    @PostMapping("/visas/{idVisa}/viser")
    @PreAuthorize("hasAuthority('PERM_VISA_SIGNER')")
    public VisaModel viser(@PathVariable Long idVisa,
                           @RequestBody ViserCommand cmd,
                           @AuthenticationPrincipal UserDetails principal) {
        return visaUseCase.viser(idVisa, cmd.statut(), cmd.commentaire(), principal.getUsername());
    }

    @PostMapping("/visas/{idVisa}/supprimer")
    @PreAuthorize("hasAuthority('PERM_VISA_DEMANDER')")
    public ResponseEntity<Void> supprimerVisa(@PathVariable Long idVisa,
                                              @AuthenticationPrincipal UserDetails principal) {
        visaUseCase.supprimer(idVisa, principal.getUsername());
        return ResponseEntity.noContent().build();
    }

    // --- Accusé de Réception ---
    @PostMapping("/courriers/{id}/accuse-reception")
    @PreAuthorize("hasAuthority('PERM_AR_GENERER')")
    public AccuseReceptionModel genererAR(@PathVariable Long id,
                                        @RequestBody(required = false) ArCommand cmd,
                                        @AuthenticationPrincipal UserDetails principal) {
        String dest = cmd != null ? cmd.destinataireExterne() : null;
        return arUseCase.generer(id, dest, principal.getUsername());
    }

    @PostMapping("/accuses-reception/{idAccuse}/marquer-envoye")
    @PreAuthorize("hasAuthority('PERM_AR_MARQUER_ENVOYE')")
    public AccuseReceptionModel marquerEnvoyeAR(@PathVariable Long idAccuse) {
        return arUseCase.marquerEnvoye(idAccuse);
    }

    // --- Projet de Réponse ---
    @PostMapping("/courriers/{id}/projet-reponse")
    @PreAuthorize("hasAuthority('PERM_PROJET_REDIGER')")
    public ProjetReponseModel enregistrerProjet(@PathVariable Long id,
                                              @RequestBody ProjetReponseCommand cmd,
                                              @AuthenticationPrincipal UserDetails principal) {
        return projetUseCase.enregistrer(id, cmd.contenuHtml(), cmd.contenuTexte(), principal.getUsername());
    }

    @GetMapping("/courriers/{id}/projet-reponse")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public ProjetReponseModel getProjet(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return projetUseCase.getByCourrier(id);
    }

    @PostMapping("/projets-reponse/{idProjet}/valider")
    @PreAuthorize("hasAuthority('PERM_PROJET_VALIDER')")
    public ProjetReponseModel validerProjet(@PathVariable Long idProjet, @AuthenticationPrincipal UserDetails principal) {
        return projetUseCase.valider(idProjet, principal.getUsername());
    }

    @GetMapping("/projets-reponse/{idProjet}/versions")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<VersionReponseModel> listerVersions(@PathVariable Long idProjet, @AuthenticationPrincipal UserDetails principal) {
        ProjetReponseModel projet = projetUseCase.get(idProjet);
        if (projet == null || projet.courrier() == null) {
            throw new jakarta.persistence.EntityNotFoundException("Projet de réponse introuvable");
        }
        securityService.verifierAccesLecture(projet.courrier().idCourrier(), principal.getUsername());
        return projetUseCase.listerVersions(idProjet);
    }

    @PostMapping("/projets-reponse/{idProjet}/generer-sortant")
    @PreAuthorize("hasAuthority('PERM_COURRIER_GENERER_SORTANT')")
    public CourrierModel genererCourrierSortant(@PathVariable Long idProjet,
                                                @RequestBody(required = false) GenererSortantCommand cmd,
                                                @AuthenticationPrincipal UserDetails principal) {
        GenererCourrierSortantUseCase.GenererSortantCommand command =
            new GenererCourrierSortantUseCase.GenererSortantCommand(
                cmd != null ? cmd.idTypeCourrier() : null,
                cmd != null ? cmd.idDestinataire() : null,
                cmd != null ? cmd.objet() : null
            );
        return genererSortantUseCase.genererDepuisProjet(idProjet, command, principal.getUsername());
    }

    // --- Relations entre courriers ---
    @GetMapping("/courriers/{id}/relations")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public CourrierRelationsDto listerRelations(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        List<CourrierLieDto> enReponseA = relationRepo.findByCible(id).stream()
            .map(CourrierRelationModel::idCourrierSource)
            .map(this::toCourrierLie)
            .filter(java.util.Objects::nonNull)
            .toList();
        List<CourrierLieDto> reponsesEmises = relationRepo.findBySource(id).stream()
            .map(CourrierRelationModel::idCourrierCible)
            .map(this::toCourrierLie)
            .filter(java.util.Objects::nonNull)
            .toList();
        return new CourrierRelationsDto(enReponseA, reponsesEmises);
    }

    private CourrierLieDto toCourrierLie(Long idCourrier) {
        if (idCourrier == null) return null;
        return courrierRepo.findById(idCourrier)
            .map(c -> new CourrierLieDto(
                c.idCourrier(), c.numeroChrono(), c.sens(), c.objet(), c.statut(), c.dateCourrier()))
            .orElse(null);
    }

    // --- Documents Courrier ---
    @PostMapping(value = "/courriers/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_AJOUTER')")
    public ResponseEntity<ReponseDocumentDto> joindreDocumentCourrier(
            @PathVariable Long id,
            @RequestParam("titre") String titre,
            @RequestParam(value = "typeDocument", required = false, defaultValue = "PIECE_JOINTE") String typeDocument,
            @RequestParam("fichier") MultipartFile fichier,
            @AuthenticationPrincipal UserDetails principal
    ) {
        securityService.verifierAccesEcriture(id, principal.getUsername());
        try {
            DocumentModel doc = documentService.joindreDocument(id, titre, fichier.getOriginalFilename(), fichier.getContentType(), typeDocument, fichier.getBytes(), principal.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(doc));
        } catch (Exception e) {
            throw new RuntimeException("Erreur upload document: " + e.getMessage(), e);
        }
    }

    @GetMapping("/courriers/{id}/documents")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public ResponseEntity<PagedResult<ReponseDocumentDto>> listerDocumentsCourrier(
            @PathVariable Long id,
            @RequestParam(required = false) String typeDocument,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int perPage,
            @AuthenticationPrincipal UserDetails principal
    ) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        PagedResult<DocumentModel> result = documentService.listerDocuments(id, typeDocument, page, perPage);
        PagedResult<ReponseDocumentDto> response = new PagedResult<>(
            result.content().stream().map(this::toDto).toList(),
            result.page(), result.size(), result.totalElements(), result.totalPages(), result.isLast()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/courriers/{id}/suggestion-classement")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public GererGedUseCase.SuggestionClassement suggestionClassement(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return gedUseCase.suggestionClassement(id, principal.getUsername());
    }

    @PostMapping("/courriers/{id}/verser-ged")
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_VERSER')")
    public GererGedUseCase.VersementCourrierResult verserGed(
            @PathVariable Long id,
            @RequestBody GererGedUseCase.VerserCourrierCommand command,
            @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return gedUseCase.verserCourrier(id, command, principal.getUsername());
    }

    // --- Journal ---
    @GetMapping("/courriers/{id}/journal")
    @PreAuthorize("hasAuthority('PERM_JOURNAL_LIRE')")
    public PagedResult<JournalAuditModel> listerJournal(@PathVariable Long id,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "20") int perPage,
                                                        @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return journalAuditPort.lister("COURRIER", id, page, perPage);
    }

    private ReponseDocumentDto toDto(DocumentModel doc) {
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/documents/")
            .path(doc.idDocument().toString())
            .path("/download")
            .toUriString();
        return new ReponseDocumentDto(
            doc.idDocument(), doc.nomFichier(), url, doc.dateAjout(), doc.format(), doc.typeDocument(),
            doc.statutDocumentaire() != null ? doc.statutDocumentaire().name() : null,
            doc.classification() != null
                ? new ClassificationBrefDto(doc.classification().id(), doc.classification().code(), doc.classification().libelle())
                : null
        );
    }

    // --- Command Records ---
    public record RejetCommand(String motif) {}
    public record TransfertCommand(Long idServiceCible, Long idResponsableCible, String observation) {}
    public record DemandeModificationTransfertCommand(String commentaire) {}
    public record ClotureTransfertCommand(String motif) {}
    public record ClassementCommand(Long idClassification) {}
    public record StatutCommand(StatutCourrier statut) {}
    public record DemandeAvisCommand(Long idDestinataire, String instruction) {}
    public record ReponseAvisCommand(String reponse) {}
    public record DemandeVisaCommand(List<Long> idSignataires) {}
    public record ViserCommand(String statut, String commentaire) {}
    public record ArCommand(String destinataireExterne) {}
    public record ProjetReponseCommand(String contenuHtml, String contenuTexte) {}
    public record GenererSortantCommand(Long idTypeCourrier, Long idDestinataire, String objet) {}
    public record ReponseDocumentDto(
        Long idDocument,
        String nomFichier,
        String url,
        LocalDateTime dateAjout,
        String format,
        String typeDocument,
        String statutDocumentaire,
        ClassificationBrefDto classification
    ) {}
    public record ClassificationBrefDto(Long id, String code, String libelle) {}
    public record CourrierLieDto(Long idCourrier, String numeroChrono, SensCourrier sens, String objet, StatutCourrier statut, java.time.LocalDate dateCourrier) {}
    public record CourrierRelationsDto(List<CourrierLieDto> enReponseA, List<CourrierLieDto> reponsesEmises) {}
}
