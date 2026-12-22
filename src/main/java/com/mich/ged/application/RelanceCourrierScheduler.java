package com.mich.ged.application;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.NotificationPort;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.NotificationModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

@Component
public class RelanceCourrierScheduler {

    private final CourrierRepositoryPort courrierRepo;
    private final UtilisateurRepositoryPort utilisateurRepo;
    private final NotificationPort notificationPort;
    private final ServiceRepositoryPort serviceRepo;

    public RelanceCourrierScheduler(CourrierRepositoryPort courrierRepo,
                                    UtilisateurRepositoryPort utilisateurRepo,
                                    NotificationPort notificationPort,
                                    ServiceRepositoryPort serviceRepo) {
        this.courrierRepo = courrierRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.notificationPort = notificationPort;
        this.serviceRepo = serviceRepo;
    }

    @Scheduled(fixedDelayString = "${ged.relance.delay-ms:900000}")
    @Transactional
    public void relancer() {
        LocalDateTime seuil = LocalDateTime.now().minusHours(48);
        List<CourrierModel> candidats = courrierRepo.findRelanceCandidates(seuil);
        for (CourrierModel c : candidats) {
            if (c.serviceTraitant() == null) continue;
            LocalDateTime now = LocalDateTime.now();
            Set<Long> deja = new HashSet<>();
            // responsable
            notifierUnique(c, c.agentResponsable(), deja, now);
            // chefs du service
            Long serviceId = c.serviceTraitant().idService();
            List<UtilisateurModel> actifs = utilisateursService(serviceId);
            for (UtilisateurModel u : actifs) {
                if (u.roles() != null && (u.roles().contains(TypeRole.CHEF_BUREAU) || u.roles().contains(TypeRole.CHEF_DIVISION) || u.roles().contains(TypeRole.DIRECTEUR))) {
                    notifierUnique(c, u, deja, now);
                }
            }
            CourrierModel maj = new CourrierModel(c.idCourrier(), c.numeroChrono(), c.sens(), c.objet(), c.typeCourrier(), c.expediteur(), c.destinataire(),
                c.dateCourrier(), c.dateArrivee(), c.echeance(), c.priorite(), c.confidentialite(), c.statut(), c.serviceTraitant(), c.agentResponsable(),
                c.createur(), c.classification(), c.referenceExterne(), c.dateCreation(), c.dateModification(), c.dateDernierChangementStatut(), now, c.visiteurExterne());
            courrierRepo.saveRelance(maj);
        }
    }

    private List<UtilisateurModel> utilisateursService(Long serviceId) {
        // fallback: scan all users via page large; simpler: use findAll and filter
        try {
            var page = utilisateurRepo.findAll(1, 5000);
            return page.content().stream().filter(u -> u.service() != null && Objects.equals(u.service().idService(), serviceId) && Boolean.TRUE.equals(u.actif())).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    private void notifierUnique(CourrierModel c, UtilisateurModel u, Set<Long> deja, LocalDateTime now) {
        if (u == null || u.idUtilisateur() == null) return;
        if (!deja.add(u.idUtilisateur())) return;
        notificationPort.envoyerNotification(new NotificationModel(null, u, u.service() != null ? u.service() : c.serviceTraitant(),
            "Relance: courrier en attente depuis 48h - " + c.numeroChrono() + " - " + c.objet(), now, false,
            "RELANCE_COURRIER", "COURRIER", c.idCourrier()));
    }
}
