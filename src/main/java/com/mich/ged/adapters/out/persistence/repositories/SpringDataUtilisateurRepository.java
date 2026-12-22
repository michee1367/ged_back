package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.UtilisateurEntity;
import com.mich.ged.domain.models.TypeRole;

@Repository
public interface SpringDataUtilisateurRepository extends JpaRepository<UtilisateurEntity, Long> {
    
    Optional<UtilisateurEntity> findByPhoneNumber(String phoneNumber);

    Optional<UtilisateurEntity> findByEmail(String email);

    Page<UtilisateurEntity> findByService_IdService(Long idService, Pageable pageable);

    long countByService_IdService(Long idService);

    @Query("Select u From UtilisateurEntity u Where u.email = :identifier Or u.phoneNumber = :identifier ")
    Optional<UtilisateurEntity> findByEmailOrPhoneNumber(@Param("identifier") String identifier);

    @Query("""
            Select u.idUtilisateur as idUtilisateur,
                   u.nom as nom,
                   u.postNom as postNom,
                   u.prenom as prenom
            From UtilisateurEntity u
            Where u.actif = true
            Order By u.nom
            """)
    List<UtilisateurProjectionIdNom> findTousActifsIdEtNom();

    @Query("""
            Select u.idUtilisateur as idUtilisateur,
                   u.nom as nom,
                   u.postNom as postNom,
                   u.prenom as prenom
            From UtilisateurEntity u Join u.roles r
            Where u.actif = true And r = :role
            Order By u.nom
            """)
    List<UtilisateurProjectionIdNom> findActifsParRole(@Param("role") TypeRole role);

}
