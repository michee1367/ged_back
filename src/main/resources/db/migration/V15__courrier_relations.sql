-- Relations entre courriers (ex: un courrier sortant répond à un courrier entrant)
CREATE TABLE courrier_relation (
    id_relation        BIGSERIAL PRIMARY KEY,
    id_courrier_source BIGINT NOT NULL,
    id_courrier_cible  BIGINT NOT NULL,
    type_relation      VARCHAR(30) NOT NULL,
    id_utilisateur     BIGINT,
    date_creation      TIMESTAMP NOT NULL,
    CONSTRAINT fk_relation_source FOREIGN KEY (id_courrier_source) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_relation_cible FOREIGN KEY (id_courrier_cible) REFERENCES courriers(id_courrier) ON DELETE CASCADE,
    CONSTRAINT fk_relation_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL,
    CONSTRAINT uq_relation UNIQUE (id_courrier_source, id_courrier_cible, type_relation)
);

CREATE INDEX idx_relation_source ON courrier_relation(id_courrier_source);
CREATE INDEX idx_relation_cible ON courrier_relation(id_courrier_cible);
