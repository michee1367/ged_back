package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.UtilisateurEntity;
import com.mich.ged.adapters.out.persistence.mappers.GenericMapper;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.UtilisateurRepositoryPort;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurBrefModel;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.EntityNotFoundException;

@Component
public class UtilisateurPersistenceAdapter implements UtilisateurRepositoryPort {

    private final SpringDataUtilisateurRepository springDataRepository;
    private final GenericMapper mapper;

    public UtilisateurPersistenceAdapter(SpringDataUtilisateurRepository springDataRepository,
                                         GenericMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public UtilisateurModel save(UtilisateurModel utilisateur) {
        UtilisateurEntity entity = mapper.toEntity(utilisateur);
        UtilisateurEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public UtilisateurModel update(UtilisateurModel utilisateur) {
        UtilisateurEntity entity = springDataRepository.findById(utilisateur.idUtilisateur())
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur n'existe pas"));
        entity = mapper.toEntity(utilisateur, entity);

        UtilisateurEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UtilisateurModel> findById(Long idUtilisateur) {
        return springDataRepository.findById(idUtilisateur)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<UtilisateurModel> findAll(int page, int perPage) {

        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage);
        Page<UtilisateurEntity> entityPage = springDataRepository.findAll(pageable);

        PagedResult<UtilisateurModel> result = mapper.withEntityPage(entityPage, mapper::toDomain);
        
        return result;
        
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UtilisateurModel> findByEmail(String email) {
        Optional<UtilisateurEntity> utilisateurOpt = springDataRepository.findByEmail(email);
        return utilisateurOpt.map(mapper::toDomain);
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UtilisateurModel> findByPhoneNumber(String phoneNumber) {
        Optional<UtilisateurEntity> entityOpt = springDataRepository.findByPhoneNumber(phoneNumber);
        return entityOpt.map(mapper::toDomain);
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UtilisateurModel> findByUsername(String username) {
        Optional<UtilisateurEntity> entity = springDataRepository.findByEmailOrPhoneNumber(username);
        return entity.map(mapper::toDomain);
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<UtilisateurModel> findByAttachedUser(UtilisateurModel utilisateurModel, int page, int perPage) {
        if (utilisateurModel.service() == null) {
            return PagedResult.empty();
        }
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage);
        Page<UtilisateurEntity> entityPage = springDataRepository.findByService_IdService(
            utilisateurModel.service().idService(), pageable
        );
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<UtilisateurModel> findAllByService(Long idService, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage);
        Page<UtilisateurEntity> entityPage = springDataRepository.findByService_IdService(idService, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAttachedUser(UtilisateurModel utilisateurModel) {
        if (utilisateurModel.service() == null) {
            return 0;
        }
        return springDataRepository.countByService_IdService(utilisateurModel.service().idService());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UtilisateurBrefModel> findTousActifsIdEtNomComplet() {
        return springDataRepository.findTousActifsIdEtNom().stream()
                .map(this::versBref)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UtilisateurBrefModel> findActifsParRole(TypeRole role) {
        return springDataRepository.findActifsParRole(role).stream()
                .map(this::versBref)
                .toList();
    }

    private UtilisateurBrefModel versBref(UtilisateurProjectionIdNom projection) {
        return new UtilisateurBrefModel(
                projection.getIdUtilisateur(),
                assemblageNomComplet(projection.getNom(), projection.getPostNom(), projection.getPrenom()));
    }

    private String assemblageNomComplet(String nom, String postNom, String prenom) {
        return Stream.of(nom, postNom, prenom)
                .filter(part -> part != null && !part.isBlank())
                .map(String::strip)
                .collect(Collectors.joining(" "));
    }

}
