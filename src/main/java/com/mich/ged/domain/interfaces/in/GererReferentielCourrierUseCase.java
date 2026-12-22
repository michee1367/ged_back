package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.TypeContact;
import com.mich.ged.domain.models.TypeCourrierModel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface GererReferentielCourrierUseCase {

    List<TypeCourrierModel> tousTypes();

    PagedResult<TypeCourrierModel> listerTypes(int page, int perPage);

    TypeCourrierModel creerType(TypeCourrierCommand command);

    TypeCourrierModel modifierType(Long idTypeCourrier, TypeCourrierCommand command);

    void supprimerType(Long idTypeCourrier);

    PagedResult<ContactModel> listerContacts(String recherche, int page, int perPage);

    ContactModel creerContact(ContactCommand command);

    ContactModel modifierContact(Long idContact, ContactCommand command);

    void supprimerContact(Long idContact);

    record TypeCourrierCommand(
        @NotBlank @Size(max = 255) String libelle,
        @NotBlank @Size(max = 50) String code,
        @NotNull SensCourrier sens,
        Integer delaiTraitementJours,
        Boolean actif
    ) {
    }

    record ContactCommand(
        @NotBlank @Size(max = 255) String nom,
        String prenom,
        @Size(max = 255) String organisation,
        @Size(max = 255) String email,
        @Size(max = 50) String telephone,
        @Size(max = 500) String adresse,
        @NotNull TypeContact typeContact,
        Boolean actif
    ) {
    }
}
