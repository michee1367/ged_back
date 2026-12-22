package com.mich.ged.domain.interfaces.out;

import java.util.List;
import java.util.Optional;

import com.mich.ged.domain.models.ClassificationNodeModel;

public interface ClassificationRepositoryPort {
    ClassificationNodeModel save(ClassificationNodeModel node);
    Optional<ClassificationNodeModel> findById(Long id);
    List<ClassificationNodeModel> tous();
    List<ClassificationNodeModel> findByParent(Long idParent);
    boolean existeCode(Long idParent, String code);
    long countEnfants(Long idParent);
}
