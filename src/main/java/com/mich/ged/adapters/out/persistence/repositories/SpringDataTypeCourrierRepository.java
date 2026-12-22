package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mich.ged.adapters.out.persistence.entities.TypeCourrierEntity;

@Repository
public interface SpringDataTypeCourrierRepository extends JpaRepository<TypeCourrierEntity, Long> {

    Optional<TypeCourrierEntity> findByCode(String code);

    boolean existsByCode(String code);
}
