package com.mich.ged.adapters.out.persistence.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.DocumentEntity;
import com.mich.ged.adapters.out.persistence.mappers.GenericMapper;
import com.mich.ged.domain.dto.DocumentQuery;
import com.mich.ged.domain.dto.DocumentScope;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.DocumentRepositoryPort;
import com.mich.ged.domain.models.DocumentModel;
import com.mich.ged.domain.models.StatutDocumentaire;
import com.mich.ged.domain.models.TypeRole;
import com.mich.ged.domain.models.UtilisateurModel;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Component
public class DocumentPersistenceAdapter implements DocumentRepositoryPort {

    private final SpringDataDocumentRepository springDataRepository;
    private final GenericMapper mapper;

    public DocumentPersistenceAdapter(SpringDataDocumentRepository springDataRepository,
                                       GenericMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public DocumentModel save(DocumentModel document) {
        DocumentEntity entity = mapper.toEntity(document);
        DocumentEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentModel> findById(Long idDocument) {
        return springDataRepository.findById(idDocument)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> findByDossierId(Long idDossier, int page, int perPage) {
        Pageable pageable = PageRequest.of(page-1, perPage);
        Page<DocumentEntity> entityPage = springDataRepository.findByDossierId(idDossier, pageable);

        return mapper.withEntityPage(entityPage, mapper::toDomain);
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> findByCourrierId(Long idCourrier, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage);
        Page<DocumentEntity> entityPage = springDataRepository.findByCourrier_IdCourrier(idCourrier, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> findByCourrierIdAndType(Long idCourrier, String typeDocument, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage);
        Page<DocumentEntity> entityPage = springDataRepository
            .findByCourrier_IdCourrierAndTypeDocument(idCourrier, typeDocument, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional
    public void deplacerAnnexes(Long idCourrierSource, String typeSource, Long idCourrierCible, String typeCible) {
        java.util.List<DocumentEntity> annexes = springDataRepository
            .findAllByCourrier_IdCourrierAndTypeDocument(idCourrierSource, typeSource);
        for (DocumentEntity doc : annexes) {
            com.mich.ged.adapters.out.persistence.entities.CourrierEntity courrier =
                new com.mich.ged.adapters.out.persistence.entities.CourrierEntity();
            courrier.setIdCourrier(idCourrierCible);
            doc.setCourrier(courrier);
            doc.setTypeDocument(typeCible);
        }
        springDataRepository.saveAll(annexes);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> findByUser(UtilisateurModel utilisateur, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page-1, 0), perPage);
        Page<DocumentEntity> entityPage = springDataRepository.findByUser(utilisateur.idUtilisateur(), pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);

        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(readOnly = true)
    public long countParVisibilite(UtilisateurModel utilisateur) {
        if (utilisateur.service() == null) {
            return 0;
        }
        return springDataRepository.countDocumentsParVisibilite(
            utilisateur.idUtilisateur(),
            utilisateur.service().idService(),
            utilisateur.roles().contains(TypeRole.SECRETAIRE_BUREAU)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> findAll(DocumentScope scope, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage, Sort.by(Sort.Direction.DESC, "dateAjout"));
        Page<DocumentEntity> entityPage = springDataRepository.findAll(documentScope(scope), pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> rechercher(DocumentQuery query, DocumentScope scope) {
        Pageable pageable = PageRequest.of(Math.max(query.page() - 1, 0), query.perPage(), Sort.by(Sort.Direction.DESC, "dateAjout"));
        Specification<DocumentEntity> specification = (root, cq, cb) -> {
            java.util.List<Predicate> predicates = new java.util.ArrayList<>();
            predicates.add(documentScopePredicate(root, cb, scope));
            if (query.origine() != null) {
                predicates.add(cb.equal(root.get("origine"), query.origine()));
            }
            if (query.statut() != null) {
                predicates.add(cb.equal(root.get("statutDocumentaire"), query.statut()));
            }
            if (query.confidentialite() != null) {
                predicates.add(cb.equal(root.get("confidentialite"), query.confidentialite()));
            }
            if (query.idClassification() != null) {
                predicates.add(cb.equal(root.get("classificationNode").get("id"), query.idClassification()));
            }
            if (Boolean.TRUE.equals(query.racineClassification())) {
                predicates.add(cb.isNull(root.get("classificationNode")));
            }
            if (query.idServiceProprietaire() != null) {
                predicates.add(cb.equal(root.get("serviceProprietaire").get("idService"), query.idServiceProprietaire()));
            }
            if (query.idCourrier() != null) {
                predicates.add(cb.equal(root.get("courrier").get("idCourrier"), query.idCourrier()));
            }
            if (query.dateDebut() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<java.time.LocalDateTime>get("dateAjout"), query.dateDebut().atStartOfDay()));
            }
            if (query.dateFin() != null) {
                predicates.add(cb.lessThan(root.<java.time.LocalDateTime>get("dateAjout"), query.dateFin().plusDays(1).atStartOfDay()));
            }
            if (query.q() != null && !query.q().isBlank()) {
                String motif = "%" + query.q().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("titre")), motif),
                    cb.like(cb.lower(root.get("description")), motif),
                    cb.like(cb.lower(root.get("motsCles")), motif)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<DocumentEntity> entityPage = springDataRepository.findAll(specification, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DocumentModel> aClasser(DocumentScope scope, int page, int perPage) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), perPage, Sort.by(Sort.Direction.DESC, "dateAjout"));
        Specification<DocumentEntity> specification = (root, cq, cb) -> cb.and(
            cb.equal(root.get("statutDocumentaire"), StatutDocumentaire.A_CLASSER),
            documentScopePredicate(root, cb, scope)
        );
        Page<DocumentEntity> entityPage = springDataRepository.findAll(specification, pageable);
        return mapper.withEntityPage(entityPage, mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAClasser(DocumentScope scope) {
        Specification<DocumentEntity> specification = (root, cq, cb) -> cb.and(
            cb.equal(root.get("statutDocumentaire"), StatutDocumentaire.A_CLASSER),
            documentScopePredicate(root, cb, scope)
        );
        return springDataRepository.count(specification);
    }

    private Specification<DocumentEntity> documentScope(DocumentScope scope) {
        return (root, query, cb) -> documentScopePredicate(root, cb, scope);
    }

    private Predicate documentScopePredicate(Root<DocumentEntity> root, CriteriaBuilder cb, DocumentScope scope) {
        if (scope == null || scope.global()) {
            return cb.conjunction();
        }
        Predicate portee;
        if (scope.idAuteur() != null) {
            portee = cb.equal(root.get("auteur").get("idUtilisateur"), scope.idAuteur());
        } else if (scope.serviceIds().isEmpty()) {
            portee = cb.disjunction();
        } else {
            portee = root.get("serviceProprietaire").get("idService").in(scope.serviceIds());
        }
        if (!scope.confidentialites().isEmpty()) {
            return cb.and(portee, root.get("confidentialite").in(scope.confidentialites()));
        }
        return portee;
    }
}
