ALTER TABLE courriers
    ADD COLUMN IF NOT EXISTS createur_id BIGINT NULL;

ALTER TABLE courriers
    ADD COLUMN IF NOT EXISTS date_dernier_changement_statut TIMESTAMP NULL;

ALTER TABLE courriers
    ADD COLUMN IF NOT EXISTS derniere_relance_at TIMESTAMP NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_courrier_createur'
    ) THEN
        ALTER TABLE courriers
            ADD CONSTRAINT fk_courrier_createur
                FOREIGN KEY (createur_id)
                REFERENCES utilisateurs(id_utilisateur)
                ON DELETE SET NULL;
    END IF;
END $$;

UPDATE courriers
SET createur_id = agent_responsable_id
WHERE createur_id IS NULL;

UPDATE courriers
SET date_dernier_changement_statut = COALESCE(date_modification, date_creation, date_arrivee, CURRENT_TIMESTAMP)
WHERE date_dernier_changement_statut IS NULL;

CREATE INDEX IF NOT EXISTS idx_courriers_createur ON courriers(createur_id);
CREATE INDEX IF NOT EXISTS idx_courriers_dernier_changement ON courriers(date_dernier_changement_statut);

CREATE TABLE IF NOT EXISTS transferts_courrier (
    id BIGSERIAL PRIMARY KEY,
    courrier_id BIGINT NOT NULL REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    service_source_id BIGINT NOT NULL REFERENCES services(id_service),
    service_cible_id BIGINT NOT NULL REFERENCES services(id_service),
    responsable_cible_id BIGINT NOT NULL REFERENCES utilisateurs(id_utilisateur),
    initiateur_id BIGINT NOT NULL REFERENCES utilisateurs(id_utilisateur),
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_COURS',
    observation TEXT,
    motif_cloture TEXT,
    date_transfert TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_cloture TIMESTAMP,
    cloture_par_id BIGINT REFERENCES utilisateurs(id_utilisateur)
);

CREATE INDEX IF NOT EXISTS idx_transferts_courrier ON transferts_courrier(courrier_id);
CREATE INDEX IF NOT EXISTS idx_transferts_statut ON transferts_courrier(statut);

ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS type VARCHAR(60) NULL;

ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS reference_type VARCHAR(60) NULL;

ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS reference_id BIGINT NULL;

CREATE INDEX IF NOT EXISTS idx_notifications_reference ON notifications(reference_type, reference_id);
