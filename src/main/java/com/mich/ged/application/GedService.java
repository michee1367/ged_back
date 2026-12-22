package com.mich.ged.application;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.dto.DocumentQuery;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererGedUseCase;
import com.mich.ged.domain.interfaces.out.ClassificationRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.DocumentAuditRepositoryPort;
import com.mich.ged.domain.interfaces.out.DocumentRepositoryPort;
import com.mich.ged.domain.interfaces.out.DocumentStoragePort;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.models.ClassificationNodeModel;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.DocumentAuditModel;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.OrigineDocument;
import com.mich.ged.domain.models.StatutDocumentaire;
import com.mich.ged.domain.models.TypeClassification;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class GedService implements GererGedUseCase {

    private final DocumentRepositoryPort documentRepo;
    private final ClassificationRepositoryPort classificationRepo;
    private final DocumentAuditRepositoryPort auditRepo;
    private final DocumentStoragePort storagePort;
    private final ServiceRepositoryPort serviceRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final DocumentSecurityService documentSecurityService;

    public GedService(DocumentRepositoryPort documentRepo,
                      ClassificationRepositoryPort classificationRepo,
                      DocumentAuditRepositoryPort auditRepo,
                      DocumentStoragePort storagePort,
                      ServiceRepositoryPort serviceRepo,
                      CourrierRepositoryPort courrierRepo,
                      DocumentSecurityService documentSecurityService) {
        this.documentRepo = documentRepo;
        this.classificationRepo = classificationRepo;
        this.auditRepo = auditRepo;
        this.storagePort = storagePort;
        this.serviceRepo = serviceRepo;
        this.courrierRepo = courrierRepo;
        this.documentSecurityService = documentSecurityService;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> lister(String nomUtilisateur, int page, int perPage) {
        return documentRepo.findAll(documentSecurityService.perimetreLecture(nomUtilisateur), page, perPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> rechercher(DocumentQuery query, String nomUtilisateur) {
        return documentRepo.rechercher(query, documentSecurityService.perimetreLecture(nomUtilisateur));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> aClasser(String nomUtilisateur, int page, int perPage) {
        return documentRepo.aClasser(documentSecurityService.perimetreLecture(nomUtilisateur), page, perPage);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAClasser(String nomUtilisateur) {
        return documentRepo.countAClasser(documentSecurityService.perimetreLecture(nomUtilisateur));
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentModel detail(Long idDocument, String nomUtilisateur) {
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierLectureDocument(document, nomUtilisateur);
        return document;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] telecharger(Long idDocument, String nomUtilisateur) {
        DocumentModel document = detail(idDocument, nomUtilisateur);
        return storagePort.telechargerFichier(document.cheminStockage());
    }

    @Override
    @Transactional
    public DocumentModel enregistrer(EnregistrerDocumentCommand command, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        if (command.contenu() == null || command.contenu().length == 0) {
            throw new IllegalArgumentException("Le fichier est obligatoire.");
        }

        ClassificationNodeModel classification = null;
        if (command.idClassification() != null) {
            classification = trouverClassification(command.idClassification());
        }

        String chemin = storagePort.stockerFichier(command.nomFichier(), command.contenu());
        DocumentModel document = new DocumentModel(
            null,
            nomAvecExtension(command.titre(), command.nomFichier(), chemin),
            chemin,
            LocalDateTime.now(),
            command.contentType(),
            null,
            null,
            command.typeDocument(),
            classification,
            OrigineDocument.INTERNE,
            StatutDocumentaire.A_CLASSER,
            command.confidentialite() != null ? command.confidentialite() : Confidentialite.INTERNE,
            acteur,
            acteur.service(),
            command.description(),
            command.motsCles(),
            sha256(command.contenu()),
            null,
            null
        );

        DocumentModel sauve = documentRepo.save(document);
        journaliser(sauve, acteur, "CREATION", "Document enregistré dans la GED");
        return sauve;
    }

    @Override
    @Transactional
    public DocumentModel enregistrerPourCourrier(Long idCourrier, EnregistrerDocumentCourrierCommand command, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        if (command.contenu() == null || command.contenu().length == 0) {
            throw new IllegalArgumentException("Le fichier est obligatoire.");
        }

        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));

        String chemin = storagePort.stockerFichier(command.nomFichier(), command.contenu());
        DocumentModel document = new DocumentModel(
            null,
            nomAvecExtension(command.titre(), command.nomFichier(), chemin),
            chemin,
            LocalDateTime.now(),
            command.contentType(),
            null,
            courrier.idCourrier(),
            command.typeDocument() != null && !command.typeDocument().isBlank() ? command.typeDocument() : "PIECE_JOINTE",
            courrier.classification(),
            OrigineDocument.COURRIER,
            StatutDocumentaire.A_CLASSER,
            courrier.confidentialite() != null ? courrier.confidentialite() : Confidentialite.INTERNE,
            acteur,
            courrier.serviceTraitant(),
            null,
            null,
            sha256(command.contenu()),
            null,
            null
        );

        DocumentModel sauve = documentRepo.save(document);
        journaliser(sauve, acteur, "CREATION", "Pièce jointe du courrier " + courrier.numeroChrono());
        return sauve;
    }

    @Override
    @Transactional
    public DocumentModel modifierMetadonnees(Long idDocument, ModifierMetadonneesCommand command, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierEcritureDocument(document, nomUtilisateur);

        DocumentModel modifie = new DocumentModel(
            document.idDocument(),
            nomAvecExtension(command.titre(), document.nomFichier(), document.cheminStockage()),
            document.cheminStockage(),
            document.dateAjout(),
            document.format(),
            document.dossier(),
            document.idCourrier(),
            command.typeDocument() != null ? command.typeDocument() : document.typeDocument(),
            document.classification(),
            document.origine(),
            document.statutDocumentaire(),
            command.confidentialite() != null ? command.confidentialite() : document.confidentialite(),
            document.auteur(),
            document.serviceProprietaire(),
            command.description() != null ? command.description() : document.description(),
            command.motsCles() != null ? command.motsCles() : document.motsCles(),
            document.hashSha256(),
            document.dateVersement(),
            document.dateArchivage()
        );

        DocumentModel sauve = documentRepo.save(modifie);
        journaliser(sauve, acteur, "MODIFICATION_METADONNEES", "Métadonnées mises à jour");
        return sauve;
    }

    @Override
    @Transactional
    public DocumentModel classer(Long idDocument, Long idClassification, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierEcritureDocument(document, nomUtilisateur);
        ClassificationNodeModel classification = trouverClassification(idClassification);

        DocumentModel classe = copier(document, classification, document.statutDocumentaire(),
            document.dateVersement(), document.dateArchivage());
        DocumentModel sauve = documentRepo.save(classe);
        journaliser(sauve, acteur, "CLASSEMENT", "Classé dans " + classification.code() + " - " + classification.libelle());
        return sauve;
    }

    @Override
    @Transactional
    public DocumentModel verser(Long idDocument, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierEcritureDocument(document, nomUtilisateur);
        if (document.classification() == null) {
            throw new IllegalStateException("Le document doit être classé avant d'être versé.");
        }
        if (document.statutDocumentaire() == StatutDocumentaire.VERSE) {
            return document;
        }

        LocalDateTime maintenant = LocalDateTime.now();
        DocumentModel verse = copier(document, document.classification(), StatutDocumentaire.VERSE, maintenant, null);
        DocumentModel sauve = documentRepo.save(verse);
        journaliser(sauve, acteur, "VERSEMENT", "Document versé dans le plan de classement");
        return sauve;
    }

    @Override
    @Transactional
    public DocumentModel archiver(Long idDocument, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierEcritureDocument(document, nomUtilisateur);
        if (document.statutDocumentaire() == StatutDocumentaire.ARCHIVE) {
            return document;
        }
        LocalDateTime maintenant = LocalDateTime.now();
        DocumentModel archive = copier(document, document.classification(), StatutDocumentaire.ARCHIVE,
            document.dateVersement(), maintenant);
        DocumentModel sauve = documentRepo.save(archive);
        journaliser(sauve, acteur, "ARCHIVAGE", "Document archivé");
        return sauve;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentAuditModel> audit(Long idDocument, String nomUtilisateur) {
        DocumentModel document = trouverDocument(idDocument);
        documentSecurityService.verifierLectureDocument(document, nomUtilisateur);
        return auditRepo.findByDocument(idDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public SuggestionClassement suggestionClassement(Long idCourrier, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        documentSecurityService.perimetreLecture(nomUtilisateur); // vérifie utilisateur connu
        // suggestion basée sur le sens + année du courrier
        List<ClassificationNodeModel> noeuds = classificationRepo.tous();
        String codeSens = courrier.sens() != null && courrier.sens().name().equals("SORTANT")
            ? "COURRIERS_SORTANTS" : "COURRIERS_ENTRANTS";
        ClassificationNodeModel noeudSens = noeuds.stream()
            .filter(n -> codeSens.equals(n.code()))
            .findFirst().orElse(null);
        if (noeudSens == null) {
            return new SuggestionClassement(null, null, null, "Aucun noeud de classement courrier trouvé.");
        }
        Integer annee = courrier.dateCourrier() != null ? courrier.dateCourrier().getYear()
            : (courrier.dateArrivee() != null ? courrier.dateArrivee().getYear() : LocalDateTime.now().getYear());
        ClassificationNodeModel noeudAnnee = noeuds.stream()
            .filter(n -> Objects.equals(n.idParent(), noeudSens.id()) && String.valueOf(annee).equals(n.code()))
            .findFirst().orElse(null);
        ClassificationNodeModel cible = noeudAnnee != null ? noeudAnnee : noeudSens;
        String chemin = cheminClassification(cible, noeuds);
        String motif = noeudAnnee != null
            ? "Suggestion basée sur le sens (" + courrier.sens() + ") et l'année " + annee + "."
            : "Suggestion basée sur le sens (" + courrier.sens() + ") ; noeud année " + annee + " absent.";
        return new SuggestionClassement(cible.id(), cible.libelle(), chemin, motif);
    }

    @Override
    @Transactional
    public VersementCourrierResult verserCourrier(Long idCourrier, VerserCourrierCommand command, String nomUtilisateur) {
        UtilisateurModel acteur = documentSecurityService.verifierEcriture(nomUtilisateur);
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        if (command == null || command.idClassification() == null) {
            throw new IllegalArgumentException("Le noeud de classement est obligatoire.");
        }
        ClassificationNodeModel classification = trouverClassification(command.idClassification());
        if (Boolean.FALSE.equals(classification.actif())) {
            throw new IllegalStateException("Le noeud de classement est inactif.");
        }

        List<DocumentModel> documents = documentRepo.findByCourrierId(idCourrier, 1, 500).content();
        List<DocumentModel> selection = documents.stream()
            .filter(d -> estDocumentAVerser(d, command))
            .toList();
        if (selection.isEmpty()) {
            throw new IllegalStateException("Aucun document à verser pour ce courrier.");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        List<Long> ids = new java.util.ArrayList<>();
        for (DocumentModel document : selection) {
            documentSecurityService.verifierEcritureDocument(document, nomUtilisateur);
            Confidentialite confidentialite = document.confidentialite() != null
                ? document.confidentialite()
                : (courrier.confidentialite() != null ? courrier.confidentialite() : Confidentialite.INTERNE);
            DocumentModel verse = new DocumentModel(
                document.idDocument(),
                document.nomFichier(),
                document.cheminStockage(),
                document.dateAjout(),
                document.format(),
                document.dossier(),
                document.idCourrier(),
                document.typeDocument(),
                classification,
                document.origine() != null ? document.origine() : OrigineDocument.COURRIER,
                StatutDocumentaire.VERSE,
                confidentialite,
                document.auteur(),
                document.serviceProprietaire() != null ? document.serviceProprietaire() : courrier.serviceTraitant(),
                document.description(),
                document.motsCles(),
                document.hashSha256(),
                maintenant,
                document.dateArchivage()
            );
            DocumentModel sauve = documentRepo.save(verse);
            journaliser(sauve, acteur, "VERSEMENT", "Document versé depuis le courrier " + courrier.numeroChrono()
                + " vers " + classification.code() + " - " + classification.libelle());
            ids.add(sauve.idDocument());
        }
        return new VersementCourrierResult(courrier.idCourrier(), classification.id(), ids.size(), ids);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassificationNodeModel> classifications() {
        return classificationRepo.tous();
    }

    @Override
    @Transactional
    public ClassificationNodeModel creerClassification(CreerClassificationCommand command) {
        if (command.code() == null || command.code().isBlank()) {
            throw new IllegalArgumentException("Le code de classification est obligatoire.");
        }
        if (command.libelle() == null || command.libelle().isBlank()) {
            throw new IllegalArgumentException("Le libellé de classification est obligatoire.");
        }
        if (command.idParent() != null) {
            ClassificationNodeModel parent = trouverClassification(command.idParent());
            verifierProfondeur(parent);
        }
        String code = command.code().trim();
        if (classificationRepo.existeCode(command.idParent(), code)) {
            throw new IllegalArgumentException("Ce code existe déjà à ce niveau du plan de classement.");
        }
        verifierService(command.idService());

        ClassificationNodeModel node = new ClassificationNodeModel(
            null,
            command.idParent(),
            code,
            command.libelle().trim(),
            command.type() != null ? command.type() : TypeClassification.ACTIVITE,
            command.idService(),
            command.ordre() != null ? command.ordre() : 0,
            true
        );
        return classificationRepo.save(node);
    }

    @Override
    @Transactional
    public ClassificationNodeModel modifierClassification(Long id, ModifierClassificationCommand command) {
        ClassificationNodeModel node = trouverClassification(id);
        String code = command.code() != null && !command.code().isBlank() ? command.code().trim() : node.code();
        String libelle = command.libelle() != null && !command.libelle().isBlank() ? command.libelle().trim() : node.libelle();
        if (!code.equals(node.code()) && classificationRepo.existeCode(node.idParent(), code)) {
            throw new IllegalArgumentException("Ce code existe déjà à ce niveau du plan de classement.");
        }
        verifierService(command.idService() != null ? command.idService() : node.idService());

        ClassificationNodeModel modifie = new ClassificationNodeModel(
            node.id(),
            node.idParent(),
            code,
            libelle,
            command.type() != null ? command.type() : node.type(),
            command.idService() != null ? command.idService() : node.idService(),
            command.ordre() != null ? command.ordre() : node.ordre(),
            command.actif() != null ? command.actif() : node.actif()
        );
        return classificationRepo.save(modifie);
    }

    @Override
    @Transactional
    public ClassificationNodeModel deplacerClassification(Long id, DeplacerClassificationCommand command) {
        ClassificationNodeModel node = trouverClassification(id);
        if (Objects.equals(id, command.idParent())) {
            throw new IllegalArgumentException("Un noeud ne peut pas etre son propre parent.");
        }
        if (command.idParent() != null) {
            ClassificationNodeModel parent = trouverClassification(command.idParent());
            verifierPasDeCycle(node, parent);
            verifierProfondeur(parent);
            if (classificationRepo.existeCode(command.idParent(), node.code())) {
                throw new IllegalArgumentException("Ce code existe déjà à ce niveau du plan de classement.");
            }
        }
        ClassificationNodeModel deplace = new ClassificationNodeModel(
            node.id(),
            command.idParent(),
            node.code(),
            node.libelle(),
            node.type(),
            node.idService(),
            node.ordre(),
            node.actif()
        );
        return classificationRepo.save(deplace);
    }

    @Override
    @Transactional
    public ClassificationNodeModel desactiverClassification(Long id) {
        ClassificationNodeModel node = trouverClassification(id);
        return classificationRepo.save(new ClassificationNodeModel(
            node.id(),
            node.idParent(),
            node.code(),
            node.libelle(),
            node.type(),
            node.idService(),
            node.ordre(),
            false
        ));
    }

    private void verifierPasDeCycle(ClassificationNodeModel node, ClassificationNodeModel nouveauParent) {
        ClassificationNodeModel courant = nouveauParent;
        Set<Long> vus = new java.util.HashSet<>();
        while (courant != null) {
            if (!vus.add(courant.id())) {
                throw new IllegalArgumentException("Cycle détecté dans le plan de classement.");
            }
            if (Objects.equals(courant.id(), node.id())) {
                throw new IllegalArgumentException("Un noeud ne peut pas etre deplace sous un de ses descendants.");
            }
            courant = courant.idParent() != null
                ? classificationRepo.findById(courant.idParent()).orElse(null)
                : null;
        }
    }

    private void verifierProfondeur(ClassificationNodeModel parent) {
        int profondeur = 0;
        ClassificationNodeModel courant = parent;
        Set<Long> vus = new java.util.HashSet<>();
        while (courant != null && vus.add(courant.id())) {
            profondeur++;
            courant = courant.idParent() != null
                ? classificationRepo.findById(courant.idParent()).orElse(null)
                : null;
        }
        if (profondeur >= 8) {
            throw new IllegalArgumentException("Profondeur maximale du plan de classement atteinte (8 niveaux).");
        }
    }

    private boolean estDocumentAVerser(DocumentModel document, VerserCourrierCommand command) {
        if (document == null || document.idDocument() == null) return false;
        if (document.statutDocumentaire() == StatutDocumentaire.ARCHIVE) return false;
        if (command.documentIds() != null && !command.documentIds().isEmpty()) {
            return command.documentIds().contains(document.idDocument());
        }
        String type = document.typeDocument() != null ? document.typeDocument().toUpperCase() : "";
        boolean inclureReponse = Boolean.TRUE.equals(command.inclureReponse());
        boolean inclureAR = Boolean.TRUE.equals(command.inclureAR());
        boolean inclureAnnexes = !Boolean.FALSE.equals(command.inclureAnnexes());
        if (type.contains("ANNEXE")) return inclureAnnexes;
        if (type.contains("REPONSE")) return inclureReponse || inclureAnnexes;
        if (type.contains("AR") || type.contains("ACCUSE")) return inclureAR;
        return true;
    }

    private String cheminClassification(ClassificationNodeModel cible, List<ClassificationNodeModel> noeuds) {
        if (cible == null) return null;
        java.util.Map<Long, ClassificationNodeModel> parId = new java.util.HashMap<>();
        for (ClassificationNodeModel n : noeuds) {
            if (n.id() != null) parId.put(n.id(), n);
        }
        java.util.LinkedList<String> parts = new java.util.LinkedList<>();
        ClassificationNodeModel courant = cible;
        int garde = 0;
        while (courant != null && garde++ < 20) {
            parts.addFirst(courant.libelle());
            courant = courant.idParent() != null ? parId.get(courant.idParent()) : null;
        }
        return String.join(" / ", parts);
    }

    private void verifierService(Long idService) {
        if (idService != null) {
            serviceRepo.findById(idService)
                .orElseThrow(() -> new EntityNotFoundException("Service introuvable"));
        }
    }

    private DocumentModel trouverDocument(Long idDocument) {
        return documentRepo.findById(idDocument)
            .orElseThrow(() -> new EntityNotFoundException("Document introuvable"));
    }

    private ClassificationNodeModel trouverClassification(Long id) {
        return classificationRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Noeud de classification introuvable"));
    }

    private DocumentModel copier(DocumentModel document, ClassificationNodeModel classification,
                                 StatutDocumentaire statut, LocalDateTime dateVersement, LocalDateTime dateArchivage) {
        return new DocumentModel(
            document.idDocument(),
            document.nomFichier(),
            document.cheminStockage(),
            document.dateAjout(),
            document.format(),
            document.dossier(),
            document.idCourrier(),
            document.typeDocument(),
            classification,
            document.origine(),
            statut,
            document.confidentialite(),
            document.auteur(),
            document.serviceProprietaire(),
            document.description(),
            document.motsCles(),
            document.hashSha256(),
            dateVersement,
            dateArchivage
        );
    }

    private void journaliser(DocumentModel document, UtilisateurModel acteur, String action, String detail) {
        auditRepo.save(new DocumentAuditModel(
            null,
            document.idDocument(),
            acteur,
            action,
            detail,
            LocalDateTime.now()
        ));
    }

    private String nomAvecExtension(String titre, String nomOriginal, String cheminStockage) {
        String choisi = (titre != null && !titre.isBlank()) ? titre.trim() : null;
        String base = choisi != null ? choisi : (nomOriginal != null ? nomOriginal.trim() : "document");
        if (aExtension(base)) {
            return base;
        }
        String extension = extensionDe(nomOriginal);
        if (extension == null) {
            extension = extensionDe(cheminStockage);
        }
        return extension != null ? base + extension : base;
    }

    private String extensionDe(String nom) {
        if (nom == null || nom.isBlank()) return null;
        String normalise = nom.replace('\\', '/');
        int slash = normalise.lastIndexOf('/');
        String fichier = slash >= 0 ? normalise.substring(slash + 1) : normalise;
        int point = fichier.lastIndexOf('.');
        if (point <= 0 || point == fichier.length() - 1) return null;
        return fichier.substring(point);
    }

    private boolean aExtension(String nom) {
        return extensionDe(nom) != null;
    }

    private String sha256(byte[] contenu) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(contenu);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
