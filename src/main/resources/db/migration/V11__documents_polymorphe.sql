-- Un document peut être rattaché à un dossier et/ou à un courrier
ALTER TABLE documents ADD COLUMN courrier_id BIGINT;
ALTER TABLE documents ADD COLUMN content_type VARCHAR(150);
ALTER TABLE documents ADD COLUMN taille BIGINT;
ALTER TABLE documents ADD COLUMN type_document VARCHAR(50);
ALTER TABLE documents ALTER COLUMN dossier_id DROP NOT NULL;

ALTER TABLE documents
    ADD CONSTRAINT fk_document_courrier FOREIGN KEY (courrier_id)
    REFERENCES courriers(id_courrier) ON DELETE CASCADE;

CREATE INDEX idx_documents_courrier ON documents(courrier_id);
CREATE INDEX idx_documents_dossier ON documents(dossier_id);
