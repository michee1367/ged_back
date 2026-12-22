package com.mich.ged.adapters.in;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererReferentielCourrierUseCase;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.TypeCourrierModel;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/referentiels/courriers")
public class ReferentielCourrierController {

    private final GererReferentielCourrierUseCase referentielUseCase;

    public ReferentielCourrierController(GererReferentielCourrierUseCase referentielUseCase) {
        this.referentielUseCase = referentielUseCase;
    }

    // =========================
    // Types de courrier
    // =========================
    @GetMapping("/types")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public PagedResult<TypeCourrierModel> listerTypes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "50") int perPage) {
        return referentielUseCase.listerTypes(page, perPage);
    }

    @GetMapping("/types/tous")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public List<TypeCourrierModel> tousTypes() {
        return referentielUseCase.tousTypes();
    }

    @PostMapping("/types")
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public ResponseEntity<TypeCourrierModel> creerType(
            @Valid @RequestBody GererReferentielCourrierUseCase.TypeCourrierCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(referentielUseCase.creerType(command));
    }

    @PutMapping("/types/{id}")
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public TypeCourrierModel modifierType(
            @PathVariable Long id,
            @Valid @RequestBody GererReferentielCourrierUseCase.TypeCourrierCommand command) {
        return referentielUseCase.modifierType(id, command);
    }

    @DeleteMapping("/types/{id}")
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public ResponseEntity<Void> supprimerType(@PathVariable Long id) {
        referentielUseCase.supprimerType(id);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // Contacts
    // =========================
    @GetMapping("/contacts")
    @PreAuthorize("hasAuthority('PERM_COURRIER_LIRE')")
    public PagedResult<ContactModel> listerContacts(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "per_page", defaultValue = "50") int perPage) {
        return referentielUseCase.listerContacts(q, page, perPage);
    }

    @PostMapping("/contacts")
    @PreAuthorize("hasAuthority('PERM_COURRIER_CREER')")
    public ResponseEntity<ContactModel> creerContact(
            @Valid @RequestBody GererReferentielCourrierUseCase.ContactCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(referentielUseCase.creerContact(command));
    }

    @PutMapping("/contacts/{id}")
    @PreAuthorize("hasAuthority('PERM_COURRIER_CREER')")
    public ContactModel modifierContact(
            @PathVariable Long id,
            @Valid @RequestBody GererReferentielCourrierUseCase.ContactCommand command) {
        return referentielUseCase.modifierContact(id, command);
    }

    @DeleteMapping("/contacts/{id}")
    @PreAuthorize("hasAuthority('PERM_REFERENTIEL_GERER')")
    public ResponseEntity<Void> supprimerContact(@PathVariable Long id) {
        referentielUseCase.supprimerContact(id);
        return ResponseEntity.noContent().build();
    }
}
