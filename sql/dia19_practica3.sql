-- Día 19, práctica 3. Ejecutar por bloques sobre academia_pro.
-- Las instrucciones de modificación se deshacen con ROLLBACK.
-- El contador AUTO_INCREMENT puede avanzar aunque se deshagan las filas.
-- Si hay un error o se interrumpe el script, ejecuta ROLLBACK manualmente.
-- Usa una conexión sin otra transacción pendiente: START TRANSACTION la confirma.
USE academia_pro;

START TRANSACTION;
-- Sofía se matricula en Docker, inicialmente sin nota.
INSERT INTO matricula (id_alumno, id_curso, fecha_matricula)
SELECT a.id_alumno, c.id_curso, '2026-12-01'
FROM alumno a CROSS JOIN curso c
WHERE a.email = 'sofia@mail.com' AND c.titulo = 'Docker Básico';

SELECT a.nombre, c.titulo, m.nota_final
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
WHERE a.email = 'sofia@mail.com' AND m.nota_final IS NULL;

UPDATE matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
SET m.nota_final = 7.25
WHERE a.email = 'sofia@mail.com' AND c.titulo = 'Docker Básico';

SELECT a.nombre, c.titulo, m.nota_final
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
WHERE a.email = 'sofia@mail.com';
ROLLBACK;

-- Pruebas que deben dar error: ejecutar individualmente si se desean probar.
-- UNIQUE: usa una pareja alumno-curso que ya exista.
-- INSERT INTO matricula (id_alumno, id_curso, fecha_matricula)
-- SELECT id_alumno, id_curso, CURRENT_DATE FROM matricula LIMIT 1;
-- FOREIGN KEY: el curso 9 no existe en los datos de partida.
-- INSERT INTO matricula (id_alumno, id_curso, fecha_matricula)
-- VALUES (5, 9, '2026-12-01');
