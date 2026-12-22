package com.mich.ged.adapters.out.persistence.repositories;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mich.ged.adapters.out.persistence.entities.CompteurChronoEntity;
import com.mich.ged.domain.interfaces.out.ChronoGeneratorPort;
import com.mich.ged.domain.models.SensCourrier;

@Component
public class CompteurChronoPersistenceAdapter implements ChronoGeneratorPort {

    private final SpringDataCompteurChronoRepository repository;

    public CompteurChronoPersistenceAdapter(SpringDataCompteurChronoRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public String genererNumero(SensCourrier sens, int annee) {
        CompteurChronoEntity compteur = repository.findForUpdate(annee, sens)
            .orElseGet(() -> {
                CompteurChronoEntity nouveau = new CompteurChronoEntity();
                nouveau.setAnnee(annee);
                nouveau.setSens(sens);
                nouveau.setDernierNumero(0L);
                return nouveau;
            });

        long prochain = compteur.getDernierNumero() + 1;
        compteur.setDernierNumero(prochain);
        repository.save(compteur);

        return String.format("%s-%d-%06d", sens.prefixeChrono(), annee, prochain);
    }
}
