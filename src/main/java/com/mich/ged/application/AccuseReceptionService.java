package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.in.GererAccuseReceptionUseCase;
import com.mich.ged.domain.interfaces.out.AccuseReceptionRepositoryPort;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.JournalAuditPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.AccuseReceptionModel;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.JournalAuditModel;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AccuseReceptionService implements GererAccuseReceptionUseCase {

    private final AccuseReceptionRepositoryPort accuseRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final JournalAuditPort journalAudit;

    public AccuseReceptionService(AccuseReceptionRepositoryPort accuseRepo,
                                  CourrierRepositoryPort courrierRepo,
                                  UtilisateurRepositoryPort utilisateurRepo,
                                  JournalAuditPort journalAudit) {
        this.accuseRepo = accuseRepo;
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.journalAudit = journalAudit;
    }

    @Override
    @Transactional
    public AccuseReceptionModel generer(Long idCourrier, String destinataireExterne, String nomUtilisateur) {
        CourrierModel courrier = courrierRepo.findById(idCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        UtilisateurModel acteur = utilisateurRepo.findByUsername(nomUtilisateur)
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        String numero = "AR-" + courrier.numeroChrono() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        LocalDateTime maintenant = LocalDateTime.now();

        AccuseReceptionModel model = new AccuseReceptionModel(
            null, courrier, numero, maintenant, acteur, destinataireExterne, false
        );

        AccuseReceptionModel saved = accuseRepo.save(model);

        journalAudit.enregistrer(new JournalAuditModel(
            null, acteur.idUtilisateur(), "GENERATION_AR", "COURRIER", courrier.idCourrier(),
            "Génération d'un accusé de réception " + numero, maintenant
        ));

        return saved;
    }

    @Override
    @Transactional
    public AccuseReceptionModel marquerEnvoye(Long idAccuse) {
        AccuseReceptionModel accuse = accuseRepo.findById(idAccuse)
            .orElseThrow(() -> new EntityNotFoundException("Accusé de réception introuvable"));

        AccuseReceptionModel misAJour = new AccuseReceptionModel(
            accuse.idAccuse(), accuse.courrier(), accuse.numero(), accuse.dateGeneration(),
            accuse.generePar(), accuse.destinataireExterne(), true
        );

        return accuseRepo.save(misAJour);
    }
}
