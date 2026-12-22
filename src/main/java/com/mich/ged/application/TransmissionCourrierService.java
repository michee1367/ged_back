package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.mich.ged.domain.interfaces.in.TransmettreCourrierUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.interfaces.out.TransfertCourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutCourrier;
import com.mich.ged.domain.models.StatutTransfert;
import com.mich.ged.domain.models.TransfertCourrierModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class TransmissionCourrierService implements TransmettreCourrierUseCase {

    private final TransfertCourrierRepositoryPort transfertRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final ServiceRepositoryPort serviceRepo;
    private final NotificationPort notificationPort;
    private final JournalAuditPort journalAuditPort;
    private final CourrierSecurityService securityService;

    public TransmissionCourrierService(
        TransfertCourrierRepositoryPort transfertRepo,
        CourrierRepositoryPort courrierRepo,
        UtilisateurRepositoryPort utilisateurRepo,
        ServiceRepositoryPort serviceRepo,
        NotificationPort notificationPort,
        JournalAuditPort journalAuditPort,
        CourrierSecurityService securityService
    ) {
        this.transfertRepo = transfertRepo;
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.serviceRepo = serviceRepo;
        this.notificationPort = notificationPort;
        this.journalAuditPort = journalAuditPort;
        this.securityService = securityService;
    }

    @Override
    public TransfertCourrierModel transmettre(Long idCourrier, Long idServiceCible, Long idResponsableCible, String observation, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable : " + idCourrier));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + nomUtilisateur));

        if (courrier.statut() == StatutCourrier.CLOTURE || courrier.statut() == StatutCourrier.ENVOYE) {
            throw new IllegalStateException("Transfert interdit sur un courrier envoyé ou clôturé");
        }

        ServiceModel serviceSource = courrier.serviceTraitant();
        ServiceModel serviceCible = serviceRepo.findById(idServiceCible)
            .orElseThrow(() -> new EntityNotFoundException("Service cible introuvable"));
        UtilisateurModel responsable = utilisateurRepo.findById(idResponsableCible)
            .orElseThrow(() -> new EntityNotFoundException("Responsable cible introuvable"));

        ServiceModel serviceActeur = acteur.service();
        if (serviceActeur == null || serviceSource == null || !Objects.equals(serviceActeur.idService(), serviceSource.idService())) {
            throw new SecurityException("Seul le service traitant peut transférer ce courrier");
        }
        if (!Objects.equals(serviceCible.idParent(), serviceSource.idService())) {
            throw new SecurityException("Le transfert n'est autorisé que vers un service fils direct");
        }
        if (responsable.service() == null || !Objects.equals(responsable.service().idService(), serviceCible.idService())) {
            throw new SecurityException("Le responsable cible doit appartenir au service cible");
        }
        verifierChaineTransfert(idCourrier, serviceSource, serviceCible);

        boolean acteurResponsable = courrier.agentResponsable() != null
            && Objects.equals(acteur.idUtilisateur(), courrier.agentResponsable().idUtilisateur());
        if (!acteurResponsable && !estChef(acteur) && !estSecretaireServiceTraitant(acteur, serviceSource)) {
            throw new SecurityException("Seul le responsable, un chef ou le secrétaire du service traitant peut transférer ce courrier");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel transfere = new CourrierModel(
            courrier.idCourrier(),
            courrier.numeroChrono(),
            courrier.sens(),
            courrier.objet(),
            courrier.typeCourrier(),
            courrier.expediteur(),
            courrier.destinataire(),
            courrier.dateCourrier(),
            courrier.dateArrivee(),
            courrier.echeance(),
            courrier.priorite(),
            courrier.confidentialite(),
            StatutCourrier.A_TRAITER,
            serviceCible,
            responsable,
            courrier.createur(),
            courrier.classification(),
            courrier.referenceExterne(),
            courrier.dateCreation(),
            maintenant,
            maintenant,
            null,
            courrier.visiteurExterne()
        );
        courrierRepo.save(transfere);

        TransfertCourrierModel transfert = transfertRepo.save(new TransfertCourrierModel(
            null,
            idCourrier,
            serviceSource,
            serviceCible,
            responsable,
            acteur,
            StatutTransfert.EN_COURS.name(),
            observation,
            null,
            maintenant,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        ));

        journal(acteur, "TRANSMISSION_COURRIER", observation, idCourrier);
        notifier(responsable, serviceCible, "TRANSFERT_EN_COURS", "Transfert : " + courrier.objet() + (observation != null ? " — " + observation : ""), idCourrier);
        return transfert;
    }

    @Override
    public TransfertCourrierModel marquerTraite(Long idTransfert, String nomUtilisateur) {
        TransfertCourrierModel transfert = transfertRepo.findById(idTransfert)
            .orElseThrow(() -> new EntityNotFoundException("Transfert introuvable : " + idTransfert));
        exigerStatut(transfert, StatutTransfert.EN_COURS, StatutTransfert.A_MODIFIE);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + nomUtilisateur));

        boolean acteurResponsableCible = transfert.responsableCible() != null
            && Objects.equals(acteur.idUtilisateur(), transfert.responsableCible().idUtilisateur());
        boolean acteurChefServiceCible = estChef(acteur)
            && acteur.service() != null && transfert.serviceCible() != null
            && Objects.equals(acteur.service().idService(), transfert.serviceCible().idService());
        if (!acteurResponsableCible && !acteurChefServiceCible) {
            throw new SecurityException("Seul le responsable cible ou un chef du service cible peut marquer ce transfert comme traité");
        }
        CourrierModel courrier = exigerCourrierChezCible(transfert);
        boolean sortantActif = transfertRepo.findByCourrier(courrier.idCourrier()).stream()
            .filter(t -> !StatutTransfert.CLOTURE.name().equals(t.statut()))
            .anyMatch(t -> t.serviceSource() != null && transfert.serviceCible() != null
                && Objects.equals(t.serviceSource().idService(), transfert.serviceCible().idService()));
        if (sortantActif) {
            throw new IllegalStateException("Clôturez d'abord le transfert sortant du service cible avant de marquer ce transfert comme traité");
        }

        TransfertCourrierModel traite = transfertRepo.save(transfert
            .withStatut(StatutTransfert.TRAITE)
            .withDateTraitement(LocalDateTime.now())
            .withTraitePar(acteur));

        journal(acteur, "TRAITEMENT_TRANSFERT", "Transfert marqué traité par le service cible", courrier.idCourrier());
        notifier(transfert.initiateur(), transfert.serviceSource(), "TRANSFERT_TRAITE", "Transfert traité : " + courrier.objet(), courrier.idCourrier());
        return traite;
    }

    @Override
    public TransfertCourrierModel demanderModification(Long idTransfert, String commentaire, String nomUtilisateur) {
        TransfertCourrierModel transfert = transfertRepo.findById(idTransfert)
            .orElseThrow(() -> new EntityNotFoundException("Transfert introuvable : " + idTransfert));
        exigerStatut(transfert, StatutTransfert.TRAITE);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + nomUtilisateur));
        verifierActionSource(transfert, acteur);
        CourrierModel courrier = exigerCourrierChezCible(transfert);

        String commentaireNettoye = commentaire == null ? "" : commentaire.trim();
        if (commentaireNettoye.isEmpty()) {
            throw new IllegalArgumentException("Un commentaire est obligatoire pour demander une modification");
        }

        TransfertCourrierModel modifie = transfertRepo.save(transfert
            .withStatut(StatutTransfert.A_MODIFIE)
            .withCommentaireModification(commentaireNettoye)
            .withDateModificationDemandee(LocalDateTime.now())
            .withModificationDemandeePar(acteur));

        journal(acteur, "MODIFICATION_TRANSFERT_DEMANDEE", commentaireNettoye, courrier.idCourrier());
        notifier(transfert.responsableCible(), transfert.serviceCible(), "TRANSFERT_A_MODIFIE", "Modification demandée : " + commentaireNettoye + " — " + courrier.objet(), courrier.idCourrier());
        return modifie;
    }

    @Override
    public TransfertCourrierModel clore(Long idTransfert, String motif, String nomUtilisateur) {
        TransfertCourrierModel transfert = transfertRepo.findById(idTransfert)
            .orElseThrow(() -> new EntityNotFoundException("Transfert introuvable : " + idTransfert));
        exigerStatut(transfert, StatutTransfert.TRAITE);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + nomUtilisateur));
        verifierActionSource(transfert, acteur);
        CourrierModel courrier = exigerCourrierChezCible(transfert);

        String motifNettoye = motif == null || motif.isBlank()
            ? "Traitement approuvé par le service émetteur"
            : motif.trim();

        TransfertCourrierModel clos = transfertRepo.save(transfert
            .withStatut(StatutTransfert.CLOTURE)
            .withMotifCloture(motifNettoye)
            .withDateCloture(LocalDateTime.now())
            .withCloturePar(acteur));

        ServiceModel source = transfert.serviceSource();
        if (source == null) {
            throw new IllegalStateException("Service émetteur du transfert introuvable");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        CourrierModel retourne = new CourrierModel(
            courrier.idCourrier(),
            courrier.numeroChrono(),
            courrier.sens(),
            courrier.objet(),
            courrier.typeCourrier(),
            courrier.expediteur(),
            courrier.destinataire(),
            courrier.dateCourrier(),
            courrier.dateArrivee(),
            courrier.echeance(),
            courrier.priorite(),
            courrier.confidentialite(),
            courrier.statut() == StatutCourrier.CLOTURE || courrier.statut() == StatutCourrier.ENVOYE
                ? courrier.statut()
                : StatutCourrier.A_TRAITER,
            source,
            acteur,
            courrier.createur(),
            courrier.classification(),
            courrier.referenceExterne(),
            courrier.dateCreation(),
            maintenant,
            maintenant,
            courrier.derniereRelanceAt(),
            courrier.visiteurExterne()
        );
        courrierRepo.save(retourne);

        journal(acteur, "CLOTURE_TRANSFERT", motifNettoye, courrier.idCourrier());
        notifier(transfert.responsableCible(), transfert.serviceCible(), "TRANSFERT_CLOTURE", "Transfert clôturé : " + motifNettoye + " — " + courrier.objet(), courrier.idCourrier());
        return clos;
    }

    @Override
    public List<TransfertCourrierModel> listerParCourrier(Long idCourrier, String nomUtilisateur) {
        securityService.verifierAccesLecture(idCourrier, nomUtilisateur);
        return transfertRepo.findByCourrier(idCourrier);
    }

    private void verifierActionSource(TransfertCourrierModel transfert, UtilisateurModel acteur) {
        ServiceModel serviceActeur = acteur.service();
        ServiceModel source = transfert.serviceSource();
        if (serviceActeur == null || source == null) {
            throw new SecurityException("Service émetteur du transfert introuvable");
        }
        if (!Objects.equals(serviceActeur.idService(), source.idService())) {
            throw new SecurityException("Seul le service source du transfert peut approuver ou demander une modification");
        }
    }

    private void verifierChaineTransfert(Long idCourrier, ServiceModel serviceSource, ServiceModel serviceCible) {
        List<TransfertCourrierModel> actifs = transfertRepo.findByCourrier(idCourrier).stream()
            .filter(t -> !StatutTransfert.CLOTURE.name().equals(t.statut()))
            .toList();

        boolean entrantBloquant = actifs.stream()
            .filter(t -> t.serviceCible() != null && Objects.equals(t.serviceCible().idService(), serviceSource.idService()))
            .anyMatch(t -> !StatutTransfert.EN_COURS.name().equals(t.statut()));
        if (entrantBloquant) {
            throw new IllegalStateException("Le transfert entrant doit être en cours (sans modification demandée ni déjà traité) avant un nouveau transfert");
        }

        boolean sortantActif = actifs.stream()
            .anyMatch(t -> t.serviceSource() != null && Objects.equals(t.serviceSource().idService(), serviceSource.idService()));
        if (sortantActif) {
            throw new IllegalStateException("Un transfert est déjà en cours depuis le service traitant");
        }

        boolean cibleActive = actifs.stream()
            .anyMatch(t -> t.serviceCible() != null && Objects.equals(t.serviceCible().idService(), serviceCible.idService()));
        if (cibleActive) {
            throw new IllegalStateException("Un transfert est déjà en cours vers ce service cible");
        }
    }

    private CourrierModel exigerCourrierChezCible(TransfertCourrierModel transfert) {
        CourrierModel courrier = courrierRepo.findById(transfert.idCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable : " + transfert.idCourrier()));
        if (transfert.serviceCible() == null || courrier.serviceTraitant() == null
            || !Objects.equals(transfert.serviceCible().idService(), courrier.serviceTraitant().idService())) {
            throw new IllegalStateException("Le courrier n'est plus chez le service cible de ce transfert");
        }
        return courrier;
    }

    private boolean estSecretaireServiceTraitant(UtilisateurModel acteur, ServiceModel service) {
        return acteur.roles() != null && acteur.roles().contains(TypeRole.SECRETAIRE_BUREAU)
            && acteur.service() != null && service != null
            && Objects.equals(acteur.service().idService(), service.idService());
    }

    private void exigerStatut(TransfertCourrierModel transfert, StatutTransfert... attendus) {
        for (StatutTransfert attendu : attendus) {
            if (attendu.name().equals(transfert.statut())) {
                return;
            }
        }
        throw new IllegalStateException("Transition interdite depuis le statut de transfert " + transfert.statut());
    }

    private boolean estChef(UtilisateurModel acteur) {
        return acteur.roles() != null && (
            acteur.roles().contains(TypeRole.DIRECTEUR)
                || acteur.roles().contains(TypeRole.CHEF_DIVISION)
                || acteur.roles().contains(TypeRole.CHEF_BUREAU)
        );
    }

    private void journal(UtilisateurModel acteur, String action, String details, Long idCourrier) {
        journalAuditPort.enregistrer(new JournalAuditModel(
            null,
            acteur.idUtilisateur(),
            action,
            "COURRIER",
            idCourrier,
            details,
            LocalDateTime.now()
        ));
    }

    private void notifier(UtilisateurModel destinataire, ServiceModel service, String type, String message, Long idCourrier) {
        if (destinataire == null) {
            return;
        }
        notificationPort.envoyerNotification(new NotificationModel(
            null,
            destinataire,
            service,
            message,
            LocalDateTime.now(),
            false,
            type,
            "COURRIER",
            idCourrier
        ));
    }
}
