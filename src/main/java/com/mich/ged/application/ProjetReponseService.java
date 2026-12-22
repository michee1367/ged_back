package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.GererProjetReponseUseCase;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.ProjetReponseRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.StatutReponse;
import com.mich.ged.domain.models.UtilisateurModel;
import com.mich.ged.domain.models.VersionReponseModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProjetReponseService implements GererProjetReponseUseCase {

    private final ProjetReponseRepositoryPort projetRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;
    private final NotificationPort notificationPort;
    private final CourrierSecurityService securityService;

    public ProjetReponseService(ProjetReponseRepositoryPort projetRepo,
                                CourrierRepositoryPort courrierRepo,
                                UtilisateurRepositoryPort utilisateurRepo,
                                JournalAuditPort journalAudit,
                                NotificationPort notificationPort,
                                CourrierSecurityService securityService) {
        this.projetRepo = projetRepo;
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
        this.notificationPort = notificationPort;
        this.securityService = securityService;
    }

    @Override
    @Transactional
    public ProjetReponseModel enregistrer(Long idCourrier, String contenuHtml, String contenuTexte, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        securityService.verifierDroitActionTraitement(idCourrier, nomUtilisateur);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        LocalDateTime maintenant = LocalDateTime.now();
        ProjetReponseModel existant = projetRepo.findByCourrier(idCourrier).orElse(null);

        ProjetReponseModel saved;
        int versionNum;

        if (existant != null) {
            versionNum = existant.versionCourante() + 1;
            saved = projetRepo.update(new ProjetReponseModel(
                existant.idProjetReponse(), courrier, contenuHtml, contenuTexte,
                StatutReponse.BROUILLON, acteur, versionNum, existant.dateCreation(), maintenant
            ));
        } else {
            versionNum = 1;
            saved = projetRepo.save(new ProjetReponseModel(
                null, courrier, contenuHtml, contenuTexte,
                StatutReponse.BROUILLON, acteur, versionNum, maintenant, maintenant
            ));
        }

        projetRepo.saveVersion(new VersionReponseModel(
            null, saved.idProjetReponse(), versionNum, contenuHtml, contenuTexte, acteur, maintenant
        ));

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "ENREGISTRER_PROJET_REPONSE", "COURRIER", idCourrier,
            "Enregistrement du projet de réponse v" + versionNum, maintenant
        ));

        return saved;
    }

    @Override
    @Transactional
    public ProjetReponseModel valider(Long idProjetReponse, String nomUtilisateur) {
        ProjetReponseModel projet = projetRepo.findById(idProjetReponse)
            .orElseThrow(() -> new EntityNotFoundException("Projet de réponse introuvable"));
        if (projet.courrier() == null || projet.courrier().idCourrier() == null) {
            throw new EntityNotFoundException("Courrier du projet introuvable");
        }
        securityService.verifierDroitActionTraitement(projet.courrier().idCourrier(), nomUtilisateur);
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        LocalDateTime maintenant = LocalDateTime.now();
        ProjetReponseModel misAJour = new ProjetReponseModel(
            projet.idProjetReponse(), projet.courrier(), projet.contenuHtml(), projet.contenuTexte(),
            StatutReponse.VALIDE, acteur, projet.versionCourante(), projet.dateCreation(), maintenant
        );

        ProjetReponseModel saved = projetRepo.update(misAJour);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "VALIDER_PROJET_REPONSE", "COURRIER", saved.courrier().idCourrier(),
            "Validation du projet de réponse", maintenant
        ));

        notifier(saved.auteur(), acteur, "Votre projet de réponse pour le courrier " + saved.courrier().numeroChrono() + " a été validé.", saved.courrier().idCourrier());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetReponseModel getByCourrier(Long idCourrier) {
        return projetRepo.findByCourrier(idCourrier).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetReponseModel get(Long idProjetReponse) {
        return projetRepo.findById(idProjetReponse).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VersionReponseModel> listerVersions(Long idProjetReponse) {
        return projetRepo.findVersionsByProjet(idProjetReponse);
    }

    private void notifier(UtilisateurModel destinataire, UtilisateurModel acteur, String message, Long idCourrier) {
        if (destinataire == null || destinataire.idUtilisateur() == null) return;
        if (Objects.equals(destinataire.idUtilisateur(), acteur.idUtilisateur())) return;
        ServiceModel service = destinataire.service() != null ? destinataire.service() : acteur.service();
        if (service == null) return;
        notificationPort.envoyerNotification(new NotificationModel(null, destinataire, service, message, LocalDateTime.now(), false, "COURRIER", "COURRIER", idCourrier));
    }
}
