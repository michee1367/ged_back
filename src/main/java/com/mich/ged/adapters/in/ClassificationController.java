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
import org.springframework.web.bind.annotation.RestController;

import com.mich.ged.domain.interfaces.in.GererGedUseCase;
import com.mich.ged.domain.models.ClassificationNodeModel;

@RestController
@RequestMapping("/classifications")
public class ClassificationController {

    private final GererGedUseCase gedUseCase;

    public ClassificationController(GererGedUseCase gedUseCase) {
        this.gedUseCase = gedUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_DOCUMENT_LIRE')")
    public List<ClassificationNodeModel> arbre() {
        return gedUseCase.classifications();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_CLASSIFICATION_GERER')")
    public ResponseEntity<ClassificationNodeModel> creer(
            @RequestBody GererGedUseCase.CreerClassificationCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gedUseCase.creerClassification(command));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CLASSIFICATION_GERER')")
    public ClassificationNodeModel modifier(
            @PathVariable Long id,
            @RequestBody GererGedUseCase.ModifierClassificationCommand command) {
        return gedUseCase.modifierClassification(id, command);
    }

    @PostMapping("/{id}/deplacer")
    @PreAuthorize("hasAuthority('PERM_CLASSIFICATION_GERER')")
    public ClassificationNodeModel deplacer(
            @PathVariable Long id,
            @RequestBody GererGedUseCase.DeplacerClassificationCommand command) {
        return gedUseCase.deplacerClassification(id, command);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_CLASSIFICATION_GERER')")
    public ClassificationNodeModel desactiver(@PathVariable Long id) {
        return gedUseCase.desactiverClassification(id);
    }
}
