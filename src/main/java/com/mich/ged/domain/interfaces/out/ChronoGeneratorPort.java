package com.mich.ged.domain.interfaces.out;

import com.mich.ged.domain.models.SensCourrier;

public interface ChronoGeneratorPort {

    String genererNumero(SensCourrier sens, int annee);
}
