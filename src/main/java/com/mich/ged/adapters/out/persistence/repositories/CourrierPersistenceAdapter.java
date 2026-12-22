package com.mich.ged.adapters.out.persistence.repositories;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.CourrierEntity;
import com.mich.ged.adapters.out.persistence.mappers.CourrierMapper;
import com.mich.ged.domain.dto.CourrierScope;
import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.out.CourrierRepositoryPort;
import com.mich.ged.domain.models.Confidentialite;
import com.mich.ged.domain.models.CourrierModel;
import com.mich.ged.domain.models.Priorite;
import com.mich.ged.domain.models.SensCourrier;
import com.mich.ged.domain.models.StatutCourrier;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Component
public class CourrierPersistenceAdapter implements CourrierRepositoryPort {

    private final SpringDataCourrierRepository repository;
    private final CourrierMapper mapper;

    public CourrierPersistenceAdapter(SpringDataCourrierRepository repository,
                                      CourrierMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CourrierModel save(CourrierModel courrier) {
        CourrierEntity saved = repository.save(mapper.toEntity(courrier));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public CourrierModel update(CourrierModel courrier) {
        CourrierEntity entity = repository.findById(courrier.idCourrier())
            .orElseThrow(() -> new EntityNotFoundException("Courrier introuvable"));
        CourrierEntity saved = repository.save(mapper.toEntity(courrier, entity));
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CourrierModel> findById(Long idCourrier) {
        return repository.findById(idCourrier).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CourrierModel> findByNumeroChrono(String numeroChrono) {
        return repository.findByNumeroChrono(numeroChrono).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> findAll(CourrierScope scope, int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage, Sort.by(Sort.Direction.DESC, "dateArrivee"));
        Page<CourrierEntity> entityPage = repository.findAll(scopeSpecification(scope), pageable);
        return toPagedResult(entityPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> findByStatuts(Collection<StatutCourrier> statuts, CourrierScope scope, int page, int perPage) {
        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage, Sort.by(Sort.Direction.DESC, "dateArrivee"));
        Specification<CourrierEntity> specification = (root, query, cb) ->
            cb.and(cb.in(root.get("statut")).value(statuts), scopePredicate(root, query, cb, scope));
        Page<CourrierEntity> entityPage = repository.findAll(specification, pageable);
        return toPagedResult(entityPage);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatuts(Collection<StatutCourrier> statuts, CourrierScope scope) {
        Specification<CourrierEntity> specification = (root, query, cb) ->
            cb.and(cb.in(root.get("statut")).value(statuts), scopePredicate(root, query, cb, scope));
        return repository.count(specification);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<CourrierModel> rechercher(
            SensCourrier sens,
            StatutCourrier statut,
            Priorite priorite,
            Long idService,
            Long idTypeCourrier,
            LocalDate dateDebut,
            LocalDate dateFin,
            String recherche,
            CourrierScope scope,
            int page,
            int perPage) {

        int pageIndex = Math.max(page - 1, 0);
        Pageable pageable = PageRequest.of(pageIndex, perPage, Sort.by(Sort.Direction.DESC, "dateArrivee"));

        Specification<CourrierEntity> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(scopePredicate(root, query, cb, scope));

            if (sens != null) {
                predicates.add(cb.equal(root.get("sens"), sens));
            }
            if (statut != null) {
                predicates.add(cb.equal(root.get("statut"), statut));
            }
            if (priorite != null) {
                predicates.add(cb.equal(root.get("priorite"), priorite));
            }
            if (idService != null) {
                predicates.add(cb.equal(root.get("serviceTraitant").get("idService"), idService));
            }
            if (idTypeCourrier != null) {
                predicates.add(cb.equal(root.get("typeCourrier").get("idTypeCourrier"), idTypeCourrier));
            }
            if (dateDebut != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("dateCourrier"), dateDebut));
            }
            if (dateFin != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<LocalDate>get("dateCourrier"), dateFin));
            }
            if (recherche != null && !recherche.isBlank()) {
                String motif = "%" + recherche.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.<String>get("objet")), motif),
                    cb.like(cb.lower(root.<String>get("numeroChrono")), motif),
                    cb.like(cb.lower(root.<String>get("referenceExterne")), motif)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<CourrierEntity> entityPage = repository.findAll(specification, pageable);
        return toPagedResult(entityPage);
    }

    private Specification<CourrierEntity> scopeSpecification(CourrierScope scope) {
        return (root, query, cb) -> scopePredicate(root, query, cb, scope);
    }

    private Predicate scopePredicate(Root<CourrierEntity> root, CriteriaQuery<?> query, CriteriaBuilder cb, CourrierScope scope) {
        if (scope == null || scope.global()) {
            return cb.conjunction();
        }
        if (scope.idVisiteurExterne() != null) {
            return cb.and(
                cb.equal(root.get("sens"), SensCourrier.ENTRANT),
                cb.equal(root.get("visiteurExterne").get("idUtilisateur"), scope.idVisiteurExterne()),
                root.get("confidentialite").in(Confidentialite.PUBLIC, Confidentialite.INTERNE)
            );
        }

        Predicate servicePredicate = scope.serviceIds().isEmpty()
            ? cb.disjunction()
            : root.get("serviceTraitant").get("idService").in(scope.serviceIds());

        java.util.List<Predicate> ors = new java.util.ArrayList<>();
        ors.add(servicePredicate);

        if (scope.idAvisDestinataireDemande() != null) {
            Subquery<Long> avisSub = query.subquery(Long.class);
            Root<com.mich.ged.adapters.out.persistence.entities.AvisEntity> avis = avisSub.from(com.mich.ged.adapters.out.persistence.entities.AvisEntity.class);
            avisSub.select(avis.get("idAvis"));
            avisSub.where(
                cb.equal(avis.get("courrier").get("idCourrier"), root.get("idCourrier")),
                cb.equal(avis.get("destinataire").get("idUtilisateur"), scope.idAvisDestinataireDemande()),
                cb.equal(avis.get("statut"), "DEMANDE")
            );
            ors.add(cb.exists(avisSub));
        }

        if (scope.idServiceActeur() != null) {
            // Service créateur conserve la visibilité (subquery pour éviter un inner join sur root).
            Subquery<Long> crSub = query.subquery(Long.class);
            Root<CourrierEntity> cr = crSub.from(CourrierEntity.class);
            crSub.select(cr.get("idCourrier"));
            crSub.where(
                cb.equal(cr.get("idCourrier"), root.get("idCourrier")),
                cb.isNotNull(cr.get("createur")),
                cb.isNotNull(cr.get("createur").get("service")),
                cb.equal(cr.get("createur").get("service").get("idService"), scope.idServiceActeur())
            );
            ors.add(cb.exists(crSub));

            // Tout service source d'un transfert conserve la visibilité.
            Subquery<Long> trSub = query.subquery(Long.class);
            Root<com.mich.ged.adapters.out.persistence.entities.TransfertCourrierEntity> tr = trSub.from(com.mich.ged.adapters.out.persistence.entities.TransfertCourrierEntity.class);
            trSub.select(tr.get("id"));
            trSub.where(
                cb.equal(tr.get("courrier").get("idCourrier"), root.get("idCourrier")),
                cb.isNotNull(tr.get("serviceSource")),
                cb.equal(tr.get("serviceSource").get("idService"), scope.idServiceActeur())
            );
            ors.add(cb.exists(trSub));
        }

        return cb.or(ors.toArray(new Predicate[0]));
    }

    private PagedResult<CourrierModel> toPagedResult(Page<CourrierEntity> entityPage) {
        return new PagedResult<>(
            entityPage.getContent().stream().map(mapper::toDomain).toList(),
            entityPage.getNumber() + 1,
            entityPage.getSize(),
            entityPage.getTotalElements(),
            entityPage.getTotalPages(),
            entityPage.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<CourrierModel> findRelanceCandidates(java.time.LocalDateTime seuil) {
        return repository.findRelanceCandidates(seuil).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public CourrierModel saveRelance(CourrierModel courrier) {
        return save(courrier);
    }
}
