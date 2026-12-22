ALTER TABLE transferts_courrier
    ADD COLUMN IF NOT EXISTS commentaire_modification TEXT;

ALTER TABLE transferts_courrier
    ADD COLUMN IF NOT EXISTS date_traitement TIMESTAMP;

ALTER TABLE transferts_courrier
    ADD COLUMN IF NOT EXISTS traite_par_id BIGINT REFERENCES utilisateurs(id_utilisateur);

ALTER TABLE transferts_courrier
    ADD COLUMN IF NOT EXISTS date_modification_demandee TIMESTAMP;

ALTER TABLE transferts_courrier
    ADD COLUMN IF NOT EXISTS modification_demandee_par_id BIGINT REFERENCES utilisateurs(id_utilisateur);
