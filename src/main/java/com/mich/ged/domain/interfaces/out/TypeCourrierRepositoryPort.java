package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.TypeCourrierModel;

public interface TypeCourrierRepositoryPort {

    TypeCourrierModel save(TypeCourrierModel typeCourrier);

    TypeCourrierModel update(TypeCourrierModel typeCourrier);

    Optional<TypeCourrierModel> findById(Long idTypeCourrier);

    Optional<TypeCourrierModel> findByCode(String code);

    boolean existsByCode(String code);

    List<TypeCourrierModel> findAll();

    PagedResult<TypeCourrierModel> findAll(int page, int perPage);

    void deleteById(Long idTypeCourrier);
}
