package com.mich.ged.domain.interfaces.out;

import com.mich.ged.domain.dto.PagedResult;
import com.mich.ged.domain.models.JournalAuditModel;

public interface JournalAuditPort {

    void enregistrer(JournalAuditModel entree);

    PagedResult<JournalAuditModel> lister(String entite, Long idEntite, int page, int perPage);
}
