package com.mich.ged.adapters.in;

import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.application.CourrierSecurityService;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.EnregistrerCourrierUseCase;
import com.mich.ged.domain.interfaces.in.ModifierCourrierUseCase;
import com.mich.ged.domain.interfaces.in.RechercherCourrierUseCase;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/courriers")
public class CourrierController {

    private final EnregistrerCourrierUseCase enregistrerUseCase;
    private final RechercherCourrierUseCase rechercherUseCase;
    private final ModifierCourrierUseCase modifierCourrierUseCase;
    private final CourrierSecurityService securityService;

    public CourrierController(EnregistrerCourrierUseCase enregistrerUseCase,
                              RechercherCourrierUseCase rechercherUseCase,
                              ModifierCourrierUseCase modifierCourrierUseCase,
                              CourrierSecurityService securityService) {
        this.enregistrerUseCase = enregistrerUseCase;
        this.rechercherUseCase = rechercherUseCase;
        this.modifierCourrierUseCase = modifierCourrierUseCase;
        this.securityService = securityService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_COURRIER_CREER')")
    public ResponseEntity<CourrierModel> enregistrer(
            @Valid @RequestBody EnregistrerCourrierUseCase.EnregistrerCourrierCommand command,
            @AuthenticationPrincipal UserDetails principal) {
        CourrierModel courrier = enregistrerUseCase.enregistrer(command, principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(courrier);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_COURRIER_CREER')")
    public ResponseEntity<CourrierModel> modifier(
            @PathVariable Long id,
            @Valid @RequestBody EnregistrerCourrierUseCase.EnregistrerCourrierCommand command,
            @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesEcriture(id, principal.getUsername());
        CourrierModel courrier = modifierCourrierUseCase.modifier(id, command, principal.getUsername());
        return ResponseEntity.ok(courrier);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public PagedResult<CourrierModel> tous(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @RequestParam(name = "inclureSousServices", defaultValue = "false") boolean inclureSousServices,
            @AuthenticationPrincipal UserDetails principal) {
        var res = rechercherUseCase.tous(securityService.perimetreLecture(principal.getUsername(), inclureSousServices), page, perPage);
        var filtered = res.content().stream().filter(c -> securityService.peutLire(c, principal.getUsername())).toList();
        return new PagedResult<>(filtered, res.page(), res.size(), (long) filtered.size(), res.totalPages(), res.isLast());
    }

    @GetMapping("/recherche")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public PagedResult<CourrierModel> rechercher(
            @RequestParam(required = false) SensCourrier sens,
            @RequestParam(required = false) StatutCourrier statut,
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) Long idService,
            @RequestParam(required = false) Long idTypeCourrier,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @RequestParam(name = "inclureSousServices", defaultValue = "false") boolean inclureSousServices,
            @AuthenticationPrincipal UserDetails principal) {

        var res = rechercherUseCase.rechercher(new RechercherCourrierUseCase.CourrierQuery(
            sens, statut, priorite, idService, idTypeCourrier, dateDebut, dateFin, q, page, perPage
        ), securityService.perimetreLecture(principal.getUsername(), inclureSousServices));
        var filtered = res.content().stream().filter(c -> securityService.peutLire(c, principal.getUsername())).toList();
        return new PagedResult<>(filtered, res.page(), res.size(), (long) filtered.size(), res.totalPages(), res.isLast());
    }

    @GetMapping("/bannettes")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<RechercherCourrierUseCase.BannetteCompteur> bannettes(
            @RequestParam(name = "inclureSousServices", defaultValue = "false") boolean inclureSousServices,
            @AuthenticationPrincipal UserDetails principal) {
        return rechercherUseCase.bannettes(securityService.perimetreLecture(principal.getUsername(), inclureSousServices));
    }

    @GetMapping("/bannettes/{code}")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public PagedResult<CourrierModel> bannette(
            @PathVariable String code,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "20") int perPage,
            @RequestParam(name = "inclureSousServices", defaultValue = "false") boolean inclureSousServices,
            @AuthenticationPrincipal UserDetails principal) {
        var res = rechercherUseCase.bannette(code, securityService.perimetreLecture(principal.getUsername(), inclureSousServices), page, perPage);
        var filtered = res.content().stream().filter(c -> securityService.peutLire(c, principal.getUsername())).toList();
        return new PagedResult<>(filtered, res.page(), res.size(), (long) filtered.size(), res.totalPages(), res.isLast());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public CourrierModel un(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        securityService.verifierAccesLecture(id, principal.getUsername());
        return rechercherUseCase.un(id);
    }
}
