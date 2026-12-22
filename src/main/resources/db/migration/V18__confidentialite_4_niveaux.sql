-- Alignement sur les quatre niveaux du cahier des charges :
-- PUBLIC, INTERNE, RESTREINT, CONFIDENTIEL.
-- Ancienne échelle : PUBLIC, INTERNE, CONFIDENTIEL, SECRET.
UPDATE courriers
SET confidentialite = CASE
    WHEN confidentialite = 'SECRET' THEN 'CONFIDENTIEL'
    WHEN confidentialite = 'CONFIDENTIEL' THEN 'RESTREINT'
    ELSE confidentialite
END;
