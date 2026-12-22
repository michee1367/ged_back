package com.mich.ged.domain.interfaces.in;

import java.util.List;

import com.mich.ged.domain.models.TransfertCourrierModel;

public interface TransmettreCourrierUseCase {
    TransfertCourrierModel transmettre(Long idCourrier, Long idServiceCible, Long idResponsableCible, String observation, String nomUtilisateur);
    TransfertCourrierModel marquerTraite(Long idTransfert, String nomUtilisateur);
    TransfertCourrierModel demanderModification(Long idTransfert, String commentaire, String nomUtilisateur);
    TransfertCourrierModel clore(Long idTransfert, String motif, String nomUtilisateur);
    List<TransfertCourrierModel> listerParCourrier(Long idCourrier, String nomUtilisateur);
}
