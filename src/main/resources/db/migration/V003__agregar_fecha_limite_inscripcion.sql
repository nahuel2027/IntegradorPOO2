ALTER TABLE taller ADD COLUMN fecha_limite_inscripcion DATE;

UPDATE taller
SET fecha_limite_inscripcion = fecha
WHERE fecha_limite_inscripcion IS NULL;

ALTER TABLE taller ALTER COLUMN fecha_limite_inscripcion SET NOT NULL;
