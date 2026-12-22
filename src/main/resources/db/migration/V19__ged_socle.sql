-- Socle GED documentaire : plan de classement, métadonnées document, audit

CREATE TABLE classification_nodes (
    id BIGSERIAL PRIMARY KEY,
    parent_id BIGINT,
    code VARCHAR(80) NOT NULL,
    libelle VARCHAR(255) NOT NULL,
    type VARCHAR(30) NOT NULL,
    service_id BIGINT,
    ordre INT NOT NULL DEFAULT 0,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_classification_parent FOREIGN KEY (parent_id) REFERENCES classification_nodes(id) ON DELETE RESTRICT,
    CONSTRAINT fk_classification_service FOREIGN KEY (service_id) REFERENCES services(id_service) ON DELETE SET NULL
);

CREATE INDEX idx_classification_parent ON classification_nodes(parent_id);
CREATE INDEX idx_classification_service ON classification_nodes(service_id);
CREATE UNIQUE INDEX uq_classification_parent_code ON classification_nodes((COALESCE(parent_id, 0)), code);

ALTER TABLE documents ADD COLUMN classification_node_id BIGINT;
ALTER TABLE documents ADD COLUMN origine VARCHAR(30) NOT NULL DEFAULT 'INTERNE';
ALTER TABLE documents ADD COLUMN statut_documentaire VARCHAR(30) NOT NULL DEFAULT 'A_CLASSER';
ALTER TABLE documents ADD COLUMN confidentialite VARCHAR(30) NOT NULL DEFAULT 'INTERNE';
ALTER TABLE documents ADD COLUMN auteur_id BIGINT;
ALTER TABLE documents ADD COLUMN service_proprietaire_id BIGINT;
ALTER TABLE documents ADD COLUMN description TEXT;
ALTER TABLE documents ADD COLUMN mots_cles VARCHAR(500);
ALTER TABLE documents ADD COLUMN hash_sha256 VARCHAR(64);
ALTER TABLE documents ADD COLUMN date_versement TIMESTAMP;
ALTER TABLE documents ADD COLUMN date_archivage TIMESTAMP;

ALTER TABLE documents
    ADD CONSTRAINT fk_document_classification FOREIGN KEY (classification_node_id)
    REFERENCES classification_nodes(id) ON DELETE SET NULL;
ALTER TABLE documents
    ADD CONSTRAINT fk_document_auteur FOREIGN KEY (auteur_id)
    REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL;
ALTER TABLE documents
    ADD CONSTRAINT fk_document_service_proprietaire FOREIGN KEY (service_proprietaire_id)
    REFERENCES services(id_service) ON DELETE SET NULL;

CREATE INDEX idx_documents_classification ON documents(classification_node_id);
CREATE INDEX idx_documents_statut_documentaire ON documents(statut_documentaire);
CREATE INDEX idx_documents_origine ON documents(origine);
CREATE INDEX idx_documents_service_proprietaire ON documents(service_proprietaire_id);
CREATE INDEX idx_documents_date_versement ON documents(date_versement);
CREATE INDEX idx_documents_hash_sha256 ON documents(hash_sha256);

CREATE TABLE document_audit (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL,
    acteur_id BIGINT,
    action VARCHAR(50) NOT NULL,
    detail TEXT,
    date_action TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_document_audit_document FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    CONSTRAINT fk_document_audit_acteur FOREIGN KEY (acteur_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE INDEX idx_document_audit_document_date ON document_audit(document_id, date_action DESC);

-- Plan de classement initial
INSERT INTO classification_nodes (id, parent_id, code, libelle, type, service_id, ordre, actif)
VALUES (1, NULL, 'GED', 'GED', 'RACINE', NULL, 0, TRUE);

INSERT INTO classification_nodes (id, parent_id, code, libelle, type, service_id, ordre, actif)
VALUES
    (2, 1, 'DIRECTIONS', 'Directions', 'DIRECTION', NULL, 1, TRUE),
    (3, 1, 'COURRIERS', 'Courriers', 'ACTIVITE', NULL, 2, TRUE),
    (4, 1, 'INTERNES', 'Documents internes', 'ACTIVITE', NULL, 3, TRUE),
    (5, 1, 'ANCIENS_DOSSIERS', 'Anciens dossiers', 'ANCIEN_DOSSIER', NULL, 4, TRUE);

INSERT INTO classification_nodes (id, parent_id, code, libelle, type, service_id, ordre, actif)
VALUES
    (6, 3, 'COURRIERS_ENTRANTS', 'Entrants', 'ACTIVITE', NULL, 1, TRUE),
    (7, 3, 'COURRIERS_SORTANTS', 'Sortants', 'ACTIVITE', NULL, 2, TRUE);

INSERT INTO classification_nodes (id, parent_id, code, libelle, type, service_id, ordre, actif)
VALUES
    (8, 6, 'ENTRANTS_2026', '2026', 'ANNEE', NULL, 1, TRUE),
    (9, 7, 'SORTANTS_2026', '2026', 'ANNEE', NULL, 1, TRUE);

SELECT setval('classification_nodes_id_seq', (SELECT MAX(id) FROM classification_nodes));

-- Documents existants : conservés mais non classés (à classer) sauf rattachement courrier/dossier laissé au Lot 4
UPDATE documents
SET origine = CASE
        WHEN courrier_id IS NOT NULL THEN 'COURRIER'
        WHEN dossier_id IS NOT NULL THEN 'DOSSIER'
        ELSE 'INTERNE'
    END,
    statut_documentaire = 'A_CLASSER',
    confidentialite = COALESCE(confidentialite, 'INTERNE');
