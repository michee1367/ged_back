-- Lien entre un courrier entrant et le compte visiteur externe qui le consulte.
ALTER TABLE courriers
    ADD COLUMN IF NOT EXISTS id_visiteur_externe BIGINT;

ALTER TABLE courriers
    DROP CONSTRAINT IF EXISTS fk_courrier_visiteur;

ALTER TABLE courriers
    ADD CONSTRAINT fk_courrier_visiteur
    FOREIGN KEY (id_visiteur_externe) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_courriers_visiteur ON courriers(id_visiteur_externe);
