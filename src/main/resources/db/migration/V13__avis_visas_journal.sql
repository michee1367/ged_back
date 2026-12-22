-- Avis, visas (parapheur) et accusés de réception
CREATE TABLE avis (
    id_avis BIGSERIAL PRIMARY KEY,
    courrier_id BIGINT NOT NULL,
    demandeur_id BIGINT,
    destinataire_id BIGINT,
    instruction TEXT,
    reponse TEXT,
    date_demande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_reponse TIMESTAMP,
    statut VARCHAR(30) NOT NULL DEFAULT 'DEMANDE',
    CONSTRAINT fk_avis_courrier FOREIGN KEY (courrier_id) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_avis_demandeur FOREIGN KEY (demandeur_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL,
    CONSTRAINT fk_avis_destinataire FOREIGN KEY (destinataire_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE TABLE visas (
    id_visa BIGSERIAL PRIMARY KEY,
    courrier_id BIGINT NOT NULL,
    signataire_id BIGINT,
    ordre INTEGER NOT NULL DEFAULT 1,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',
    commentaire TEXT,
    date_visa TIMESTAMP,
    CONSTRAINT fk_visa_courrier FOREIGN KEY (courrier_id) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_visa_signataire FOREIGN KEY (signataire_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE TABLE accuses_reception (
    id_accuse BIGSERIAL PRIMARY KEY,
    courrier_id BIGINT NOT NULL,
    numero VARCHAR(50) NOT NULL,
    date_generation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    genere_par_id BIGINT,
    destinataire_externe VARCHAR(500),
    envoye BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_accuse_courrier FOREIGN KEY (courrier_id) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_accuse_utilisateur FOREIGN KEY (genere_par_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

-- Journal d'audit transversal
CREATE TABLE journal_audit (
    id_journal BIGSERIAL PRIMARY KEY,
    utilisateur_id BIGINT,
    action VARCHAR(100) NOT NULL,
    entite VARCHAR(100),
    id_entite BIGINT,
    details TEXT,
    date_action TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_journal_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE INDEX idx_avis_courrier ON avis(courrier_id);
CREATE INDEX idx_visas_courrier ON visas(courrier_id);
CREATE INDEX idx_accuses_courrier ON accuses_reception(courrier_id);
CREATE INDEX idx_journal_entite ON journal_audit(entite, id_entite);
CREATE INDEX idx_journal_date ON journal_audit(date_action);
