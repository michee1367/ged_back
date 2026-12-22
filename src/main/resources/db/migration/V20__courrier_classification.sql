ALTER TABLE courriers
    ADD COLUMN IF NOT EXISTS classification_node_id BIGINT NULL;

ALTER TABLE courriers
    ADD CONSTRAINT fk_courrier_classification
        FOREIGN KEY (classification_node_id)
        REFERENCES classification_nodes(id)
        ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_courriers_classification_node ON courriers(classification_node_id);

UPDATE courriers c
SET classification_node_id = COALESCE(
    (
        SELECT y.id
        FROM classification_nodes y
        JOIN classification_nodes s ON s.id = y.parent_id
        WHERE y.actif = TRUE
          AND s.actif = TRUE
          AND s.code = CASE c.sens
              WHEN 'ENTRANT' THEN 'COURRIERS_ENTRANTS'
              WHEN 'SORTANT' THEN 'COURRIERS_SORTANTS'
              ELSE 'INTERNES'
          END
          AND y.code IN (
              CAST(EXTRACT(YEAR FROM COALESCE(c.date_courrier, c.date_arrivee::date)) AS TEXT),
              CONCAT(CASE c.sens
                  WHEN 'SORTANT' THEN 'SORTANTS_'
                  WHEN 'INTERNE' THEN 'INTERNES_'
                  ELSE 'ENTRANTS_'
              END, EXTRACT(YEAR FROM COALESCE(c.date_courrier, c.date_arrivee::date)))
          )
        ORDER BY CASE WHEN y.code = CAST(EXTRACT(YEAR FROM COALESCE(c.date_courrier, c.date_arrivee::date)) AS TEXT) THEN 0 ELSE 1 END
        LIMIT 1
    ),
    (
        SELECT s.id
        FROM classification_nodes s
        WHERE s.actif = TRUE
          AND s.code = CASE c.sens
              WHEN 'ENTRANT' THEN 'COURRIERS_ENTRANTS'
              WHEN 'SORTANT' THEN 'COURRIERS_SORTANTS'
              ELSE 'INTERNES'
          END
        LIMIT 1
    )
)
WHERE c.classification_node_id IS NULL;

UPDATE documents d
SET classification_node_id = c.classification_node_id
FROM courriers c
WHERE d.courrier_id = c.id_courrier
  AND c.classification_node_id IS NOT NULL
  AND d.classification_node_id IS NULL;
