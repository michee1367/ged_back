package com.mich.ged.application;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.interfaces.in.GererServiceUseCase;
import com.mich.ged.domain.interfaces.out.ServiceRepositoryPort;
import com.mich.ged.domain.models.ServiceModel;
import com.mich.ged.domain.models.TypeService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class GererServiceImp implements GererServiceUseCase {
    @Autowired
    private ServiceRepositoryPort serviceRepo;

    @Override
    public PagedResult<ServiceModel> lister(int page, int perPage) {
        return serviceRepo.findAll(page, perPage);
    }

    @Override
    public ServiceModel enregistrer(CreerServiceCommand data) {
        verifierParent(null, data.idParent());

        ServiceModel service = new ServiceModel(
            data.idService(),
            data.nom(),
            data.code(),
            data.typeService() != null ? data.typeService() : TypeService.SERVICE,
            data.idParent()
        );

        return serviceRepo.save(service);
    }

    @Override
    public ServiceModel modifier(Long idService, CreerServiceCommand data) {
        ServiceModel existant = serviceRepo.findById(idService).orElseThrow(
            () -> new EntityNotFoundException("Le service n'existe pas")
        );

        verifierParent(idService, data.idParent());

        ServiceModel service = new ServiceModel(
            existant.idService(),
            data.nom(),
            data.code(),
            data.typeService() != null ? data.typeService() : existant.typeService(),
            data.idParent()
        );

        return serviceRepo.update(service);
    }

    private void verifierParent(Long idService, Long idParent) {
        if (idParent == null) {
            return;
        }
        if (Objects.equals(idService, idParent)) {
            throw new IllegalArgumentException("Un service ne peut pas être son propre parent.");
        }
        if (serviceRepo.findById(idParent).isEmpty()) {
            throw new EntityNotFoundException("Le service parent n'existe pas");
        }

        Set<Long> vus = new HashSet<>();
        Long courant = idParent;
        while (courant != null && vus.add(courant)) {
            if (Objects.equals(courant, idService)) {
                throw new IllegalArgumentException("La hiérarchie des services ne peut pas contenir de cycle.");
            }
            courant = serviceRepo.findById(courant)
                .map(ServiceModel::idParent)
                .orElse(null);
        }
    }
}
