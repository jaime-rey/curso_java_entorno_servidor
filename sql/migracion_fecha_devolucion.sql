-- Migración no destructiva para bases biblioteca ya creadas.
-- Ejecutar una sola vez; los préstamos existentes quedan como activos.
USE biblioteca;

ALTER TABLE prestamo
    ADD COLUMN fecha_devolucion DATE NULL,
    ADD INDEX idx_prestamo_libro_devolucion (id_libro, fecha_devolucion);

UPDATE libro l
SET disponible = NOT EXISTS (
    SELECT 1
    FROM prestamo p
    WHERE p.id_libro = l.id_libro
      AND p.fecha_devolucion IS NULL
);

ALTER TABLE libro
    MODIFY disponible BOOLEAN NOT NULL DEFAULT TRUE;
