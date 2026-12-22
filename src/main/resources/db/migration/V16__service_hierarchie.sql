-- Hiérarchie organisationnelle des services.
-- type_service : DIRECTION > DIVISION > BUREAU > SERVICE > ETABLISSEMENT
ALTER TABLE services
    ADD COLUMN IF NOT EXISTS type_service VARCHAR(30) NOT NULL DEFAULT 'SERVICE';

ALTER TABLE services
    ADD COLUMN IF NOT EXISTS parent_id BIGINT;

ALTER TABLE services
    DROP CONSTRAINT IF EXISTS fk_service_parent;

ALTER TABLE services
    ADD CONSTRAINT fk_service_parent
    FOREIGN KEY (parent_id) REFERENCES services(id_service) ON DELETE SET NULL;

-- Les entités existantes nommées « Direction » / « Cabinet » / « Secrétariat Général »
-- sont rattachées au niveau DIRECTION.
UPDATE services
SET type_service = 'DIRECTION'
WHERE code IN ('CAB', 'SG', 'DRH', 'DIRINF');

CREATE INDEX IF NOT EXISTS idx_services_parent ON services(parent_id);
