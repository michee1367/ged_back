package com.mich.ged.adapters.out.persistence.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.ContactEntity;

@Repository
public interface SpringDataContactRepository extends JpaRepository<ContactEntity, Long> {

    @Query("select c from ContactEntity c "
        + "where lower(c.nom) like lower(concat('%', :recherche, '%')) "
        + "or lower(coalesce(c.prenom, '')) like lower(concat('%', :recherche, '%')) "
        + "or lower(coalesce(c.organisation, '')) like lower(concat('%', :recherche, '%')) "
        + "or lower(coalesce(c.email, '')) like lower(concat('%', :recherche, '%'))")
    Page<ContactEntity> rechercher(@Param("recherche") String recherche, Pageable pageable);
}
