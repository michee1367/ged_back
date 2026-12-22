package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.ClassificationNodeEntity;

@Repository
public interface SpringDataClassificationRepository extends JpaRepository<ClassificationNodeEntity, Long> {

    List<ClassificationNodeEntity> findAllByOrderByOrdreAscLibelleAsc();

    List<ClassificationNodeEntity> findByParent_IdOrderByOrdreAscLibelleAsc(Long idParent);

    List<ClassificationNodeEntity> findByParentIsNullOrderByOrdreAscLibelleAsc();

    @Query("select count(c) from ClassificationNodeEntity c where c.parent.id = :idParent")
    long countByParent(@Param("idParent") Long idParent);

    @Query("select count(c) from ClassificationNodeEntity c where c.parent is null and c.code = :code")
    long countRacineByCode(@Param("code") String code);

    @Query("select count(c) from ClassificationNodeEntity c where c.parent.id = :idParent and c.code = :code")
    long countByParentAndCode(@Param("idParent") Long idParent, @Param("code") String code);
}
