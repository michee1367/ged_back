-- Table principale du module Courrier
CREATE TABLE courriers (
    id_courrier BIGSERIAL PRIMARY KEY,
    numero_chrono VARCHAR(50) NOT NULL UNIQUE,
    sens VARCHAR(30) NOT NULL,
    objet VARCHAR(500) NOT NULL,
    type_courrier_id BIGINT NOT NULL,
    expediteur_id BIGINT,
    destinataire_id BIGINT,
    date_courrier DATE,
    date_arrivee TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    echeance DATE,
    priorite VARCHAR(30) NOT NULL DEFAULT 'NORMALE',
    confidentialite VARCHAR(30) NOT NULL DEFAULT 'INTERNE',
    statut VARCHAR(30) NOT NULL DEFAULT 'ENREGISTRE',
    service_traitant_id BIGINT,
    agent_responsable_id BIGINT,
    dossier_id BIGINT,
    reference_externe VARCHAR(255),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP,
    CONSTRAINT fk_courrier_type FOREIGN KEY (type_courrier_id) REFERENCES types_courrier(id_type_courrier),
    CONSTRAINT fk_courrier_expediteur FOREIGN KEY (expediteur_id) REFERENCES contacts(id_contact) ON DELETE SET NULL,
    CONSTRAINT fk_courrier_destinataire FOREIGN KEY (destinataire_id) REFERENCES contacts(id_contact) ON DELETE SET NULL,
    CONSTRAINT fk_courrier_service FOREIGN KEY (service_traitant_id) REFERENCES services(id_service) ON DELETE SET NULL,
    CONSTRAINT fk_courrier_agent FOREIGN KEY (agent_responsable_id) REFERENCES utilisateurs(id_utilisateur) ON DELETE SET NULL,
    CONSTRAINT fk_courrier_dossier FOREIGN KEY (dossier_id) REFERENCES dossiers(id) ON DELETE SET NULL
);

CREATE INDEX idx_courriers_numero ON courriers(numero_chrono);
CREATE INDEX idx_courriers_sens ON courriers(sens);
CREATE INDEX idx_courriers_statut ON courriers(statut);
CREATE INDEX idx_courriers_service ON courriers(service_traitant_id);
CREATE INDEX idx_courriers_dossier ON courriers(dossier_id);
CREATE INDEX idx_courriers_date_arrivee ON courriers(date_arrivee);
CREATE INDEX idx_courriers_date_courrier ON courriers(date_courrier);
