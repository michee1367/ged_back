package com.mich.ged.application;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.interfaces.out.VisaRepositoryPort;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;
import com.mich.ged.domain.models.VisaModel;

/**
 * Règle métier du circuit de visa (assouplie).
 *
 * Envoi/clôture autorisés dès qu'au moins un visa est VISE/VALIDE
 * par un chef appartenant au service traitant du courrier ou à un de ses services parents.
 */
@Service
public class VisaCircuitPolicy {

    private static final Set<String> STATUTS_VALIDES = Set.of("VISE", "VALIDE");

    private static final Set<TypeRole> ROLES_CHEF = Set.of(
        TypeRole.DIRECTEUR,
        TypeRole.CHEF_DIVISION,
        TypeRole.CHEF_BUREAU,
        TypeRole.SECRETAIRE_GENERAL,
        TypeRole.CABINET,
        TypeRole.MINISTRE
    );

    private final VisaRepositoryPort visaRepo;
    private final CourrierRepositoryPort courrierRepo;
    private final ServiceRepositoryPort serviceRepo;

    public VisaCircuitPolicy(VisaRepositoryPort visaRepo,
                             CourrierRepositoryPort courrierRepo,
                             ServiceRepositoryPort serviceRepo) {
        this.visaRepo = visaRepo;
        this.courrierRepo = courrierRepo;
        this.serviceRepo = serviceRepo;
    }

    public void verifierCircuitValide(Long idCourrier) {
        List<VisaModel> visas = visaRepo.findByCourrier(idCourrier);
        CourrierModel courrier = courrierRepo.findById(idCourrier).orElse(null);
        if (courrier == null) {
            throw new IllegalArgumentException("Courrier introuvable");
        }
        Set<Long> chaineService = idsServiceEtAncetres(courrier.serviceTraitant() != null ? courrier.serviceTraitant().idService() : null);
        boolean ok = visas.stream().anyMatch(v -> estVisaValide(v) && estChefDansChaine(v, chaineService));
        if (!ok) {
            throw new IllegalArgumentException(
                "Un visa validé (VISE/VALIDE) d'un chef du service traitant ou d'un service parent est requis avant l'envoi/la clôture."
            );
        }
    }

    public boolean estVisaValide(VisaModel visa) {
        return visa.statut() != null
            && STATUTS_VALIDES.contains(visa.statut().toUpperCase(Locale.ROOT));
    }

    public boolean estChefDansChaine(VisaModel visa, Set<Long> chaineServiceIds) {
        if (visa.signataire() == null || visa.signataire().roles() == null || visa.signataire().service() == null) return false;
        boolean chef = visa.signataire().roles().stream().anyMatch(ROLES_CHEF::contains);
        if (!chef) return false;
        Long idServiceSignataire = visa.signataire().service().idService();
        return idServiceSignataire != null && chaineServiceIds.contains(idServiceSignataire);
    }

    public boolean estChefHabilite(UtilisateurModel signataire, Long idServiceTraitant) {
        if (signataire == null || signataire.roles() == null || signataire.service() == null) return false;
        boolean chef = signataire.roles().stream().anyMatch(ROLES_CHEF::contains);
        if (!chef) return false;
        Long idServiceSignataire = signataire.service().idService();
        return idServiceSignataire != null && idsServiceEtAncetres(idServiceTraitant).contains(idServiceSignataire);
    }

    public Set<Long> idsServiceEtAncetres(Long serviceId) {
        Set<Long> ids = new HashSet<>();
        Long courant = serviceId;
        Set<Long> vus = new HashSet<>();
        while (courant != null && vus.add(courant)) {
            ids.add(courant);
            Long parent = serviceRepo.findById(courant).map(ServiceModel::idParent).orElse(null);
            courant = parent;
        }
        return ids;
    }
}