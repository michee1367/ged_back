-- Référentiels du module Courrier
CREATE TABLE types_courrier (
    id_type_courrier BIGSERIAL PRIMARY KEY,
    libelle VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    sens VARCHAR(30) NOT NULL,
    delai_traitement_jours INTEGER,
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE contacts (
    id_contact BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255),
    organisation VARCHAR(255),
    email VARCHAR(255),
    telephone VARCHAR(50),
    adresse VARCHAR(500),
    type_contact VARCHAR(30) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_contacts_nom ON contacts(nom);
CREATE INDEX idx_contacts_organisation ON contacts(organisation);

-- Compteurs de chrono (génération séquentielle par année et sens)
CREATE TABLE compteurs_chrono (
    id_compteur BIGSERIAL PRIMARY KEY,
    annee INTEGER NOT NULL,
    sens VARCHAR(30) NOT NULL,
    dernier_numero BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_compteur_annee_sens UNIQUE (annee, sens)
);

INSERT INTO types_courrier (libelle, code, sens, delai_traitement_jours, actif) VALUES
    ('Courrier entrant', 'ENTRANT', 'ENTRANT', 15, TRUE),
    ('Courrier sortant', 'SORTANT', 'SORTANT', 15, TRUE),
    ('Note interne', 'INTERNE', 'INTERNE', 10, TRUE);
