package com.mich.ged.domain.interfaces.in;

import java.time.LocalDate;

import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface EnregistrerCourrierUseCase {

    CourrierModel enregistrer(EnregistrerCourrierCommand command, String nomUtilisateur);

    record EnregistrerCourrierCommand(
        @NotNull SensCourrier sens,
        @NotBlank @Size(max = 500) String objet,
        @NotNull Long idTypeCourrier,
        Long idExpediteur,
        Long idDestinataire,
        LocalDate dateCourrier,
        LocalDate echeance,
        Priorite priorite,
        Confidentialite confidentialite,
        @Size(max = 255) String referenceExterne,
        Long idVisiteurExterne,
        Long idClassification,
        Long idAgentResponsable
    ) {
        public EnregistrerCourrierCommand(SensCourrier sens, String objet, Long idTypeCourrier, Long idExpediteur, Long idDestinataire,
            LocalDate dateCourrier, LocalDate echeance, Priorite priorite, Confidentialite confidentialite, String referenceExterne,
            Long idVisiteurExterne, Long idClassification) {
            this(sens, objet, idTypeCourrier, idExpediteur, idDestinataire, dateCourrier, echeance, priorite, confidentialite, referenceExterne, idVisiteurExterne, idClassification, null);
        }
    }
}
