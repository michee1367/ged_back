package com.mich.ged.adapters.out.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.ProjetReponseEntity;
import com.mich.ged.adapters.out.persistence.entities.VersionReponseEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierWorkflowMapper;
import com.mich.ged.domain.interfaces.out.ProjetReponseRepositoryPort;
import com.mich.ged.domain.models.ProjetReponseModel;
import com.mich.ged.domain.models.VersionReponseModel;

@Component
public class ProjetReponsePersistenceAdapter implements ProjetReponseRepositoryPort {

    private final SpringDataProjetReponseRepository projetRepository;
    private final SpringDataVersionReponseRepository versionRepository;
    private final CourrierWorkflowMapper mapper;

    public ProjetReponsePersistenceAdapter(SpringDataProjetReponseRepository projetRepository,
                                           SpringDataVersionReponseRepository versionRepository,
                                           CourrierWorkflowMapper mapper) {
        this.projetRepository = projetRepository;
        this.versionRepository = versionRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ProjetReponseModel save(ProjetReponseModel projet) {
        ProjetReponseEntity entity = mapper.toEntity(projet);
        ProjetReponseEntity saved = projetRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public ProjetReponseModel update(ProjetReponseModel projet) {
        return save(projet);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjetReponseModel> findById(Long idProjetReponse) {
        return projetRepository.findById(idProjetReponse).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjetReponseModel> findByCourrier(Long idCourrier) {
        return projetRepository.findFirstByCourrier_IdCourrierOrderByDateModificationDesc(idCourrier)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public VersionReponseModel saveVersion(VersionReponseModel version) {
        VersionReponseEntity entity = mapper.toEntity(version);
        VersionReponseEntity saved = versionRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VersionReponseModel> findVersionsByProjet(Long idProjetReponse) {
        return versionRepository.findByProjetReponse_IdProjetReponseOrderByNumeroVersionDesc(idProjetReponse)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }
}
