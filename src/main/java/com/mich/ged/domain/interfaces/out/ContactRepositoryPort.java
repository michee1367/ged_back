package com.mich.ged.domain.interfaces.out;

import java.util.Optional;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.ContactModel;

public interface ContactRepositoryPort {

    ContactModel save(ContactModel contact);

    ContactModel update(ContactModel contact);

    Optional<ContactModel> findById(Long idContact);

    PagedResult<ContactModel> rechercher(String recherche, int page, int perPage);

    void deleteById(Long idContact);
}
