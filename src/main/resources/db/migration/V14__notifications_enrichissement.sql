-- Enrichissement des notifications pour le module Courrier
ALTER TABLE notifications ADD COLUMN type_notification VARCHAR(50);
ALTER TABLE notifications ADD COLUMN entite VARCHAR(100);
ALTER TABLE notifications ADD COLUMN id_entite BIGINT;
ALTER TABLE notifications ADD COLUMN lien VARCHAR(255);

CREATE INDEX idx_notifications_entite ON notifications(entite, id_entite);
