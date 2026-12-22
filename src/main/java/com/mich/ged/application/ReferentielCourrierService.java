package com.mich.ged.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererReferentielCourrierUseCase;
import com.mich.ged.domain.interfaces.out.ContactRepositoryPort;
import com.mich.ged.domain.interfaces.out.TypeCourrierRepositoryPort;
import com.mich.ged.domain.models.ContactModel;
import com.mich.ged.domain.models.TypeCourrierModel;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ReferentielCourrierService implements GererReferentielCourrierUseCase {

    private final TypeCourrierRepositoryPort typeCourrierRepo;
    private final ContactRepositoryPort contactRepo;

    public ReferentielCourrierService(TypeCourrierRepositoryPort typeCourrierRepo,
                                      ContactRepositoryPort contactRepo) {
        this.typeCourrierRepo = typeCourrierRepo;
        this.contactRepo = contactRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeCourrierModel> tousTypes() {
        return typeCourrierRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TypeCourrierModel> listerTypes(int page, int perPage) {
        return typeCourrierRepo.findAll(page, perPage);
    }

    @Override
    @Transactional
    public TypeCourrierModel creerType(TypeCourrierCommand command) {
        if (typeCourrierRepo.existsByCode(command.code())) {
            throw new IllegalArgumentException("Un type de courrier utilise déjà le code " + command.code());
        }
        TypeCourrierModel type = new TypeCourrierModel(
            null,
            command.libelle().trim(),
            command.code().trim(),
            command.sens(),
            command.delaiTraitementJours(),
            command.actif() != null ? command.actif() : Boolean.TRUE
        );
        return typeCourrierRepo.save(type);
    }

    @Override
    @Transactional
    public TypeCourrierModel modifierType(Long idTypeCourrier, TypeCourrierCommand command) {
        TypeCourrierModel existant = typeCourrierRepo.findById(idTypeCourrier)
            .orElseThrow(() -> new EntityNotFoundException("Type de courrier introuvable"));

        if (!existant.code().equalsIgnoreCase(command.code()) && typeCourrierRepo.existsByCode(command.code())) {
            throw new IllegalArgumentException("Un type de courrier utilise déjà le code " + command.code());
        }

        TypeCourrierModel misAJour = new TypeCourrierModel(
            idTypeCourrier,
            command.libelle().trim(),
            command.code().trim(),
            command.sens(),
            command.delaiTraitementJours(),
            command.actif() != null ? command.actif() : existant.actif()
        );
        return typeCourrierRepo.update(misAJour);
    }

    @Override
    @Transactional
    public void supprimerType(Long idTypeCourrier) {
        typeCourrierRepo.deleteById(idTypeCourrier);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ContactModel> listerContacts(String recherche, int page, int perPage) {
        return contactRepo.rechercher(recherche, page, perPage);
    }

    @Override
    @Transactional
    public ContactModel creerContact(ContactCommand command) {
        ContactModel contact = new ContactModel(
            null,
            command.nom().trim(),
            command.prenom(),
            command.organisation(),
            command.email(),
            command.telephone(),
            command.adresse(),
            command.typeContact(),
            command.actif() != null ? command.actif() : Boolean.TRUE
        );
        return contactRepo.save(contact);
    }

    @Override
    @Transactional
    public ContactModel modifierContact(Long idContact, ContactCommand command) {
        ContactModel existant = contactRepo.findById(idContact)
            .orElseThrow(() -> new EntityNotFoundException("Contact introuvable"));

        ContactModel misAJour = new ContactModel(
            idContact,
            command.nom().trim(),
            command.prenom(),
            command.organisation(),
            command.email(),
            command.telephone(),
            command.adresse(),
            command.typeContact(),
            command.actif() != null ? command.actif() : existant.actif()
        );
        return contactRepo.update(misAJour);
    }

    @Override
    @Transactional
    public void supprimerContact(Long idContact) {
        contactRepo.deleteById(idContact);
    }
}
