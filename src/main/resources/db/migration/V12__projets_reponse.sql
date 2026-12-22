-- Projet de réponse éditable et versions successives
CREATE TABLE projets_reponse (
    id_projet_reponse BIGSERIAL PRIMARY KEY,
    courrier_id BIGINT NOT NULL,
    contenu_html TEXT,
    contenu_texte TEXT,
    statut VARCHAR(30) NOT NULL DEFAULT 'BROUILLON',
    auteur_id BIGINT,
    version_courante INTEGER NOT NULL DEFAULT 0,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP,
    CONSTRAINT fk_projet_courrier FOREIGN KEY (courrier_id) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_projet_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE TABLE versions_reponse (
    id_version BIGSERIAL PRIMARY KEY,
    projet_reponse_id BIGINT NOT NULL,
    numero_version INTEGER NOT NULL,
    contenu_html TEXT,
    contenu_texte TEXT,
    auteur_id BIGINT,
    date_version TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_version_projet FOREIGN KEY (projet_reponse_id) REFERENCES projets_reponse(id_projet_reponse) ON DELETE CASCADE,
    CONSTRAINT fk_version_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL
);

CREATE INDEX idx_projets_reponse_courrier ON projets_reponse(courrier_id);
CREATE INDEX idx_versions_reponse_projet ON versions_reponse(projet_reponse_id);
