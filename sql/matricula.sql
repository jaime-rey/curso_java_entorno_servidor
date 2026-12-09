-- SQLBook: Code
-- Active: 1795011690827@@127.0.0.1@3307@academia_pro
-- Active: 1795011690827@@127.0.0.1@3307@prueba_restricciones
SELECT
-- a = alumno
a.nombre AS alumno,
-- c = curso
c.titulo AS curso,
-- m = matricula
m.fecha_matricula,
m.nota_final
-- El alias va justo detrás del nombre de la tabla: «matricula, a partir de ahora
-- m»
FROM matricula m
INNER JOIN alumno a ON m.id_alumno = a.id_alumno
INNER JOIN curso c ON m.id_curso = c.id_curso
-- Por alumno (A-Z) y, dentro de cada alumno, de la nota más alta a la más baja
ORDER BY a.nombre ASC, m.nota_final DESC;

SELECT
a.nombre AS alumno,
a.ciudad,              
c.titulo AS curso,
m.nota_final
FROM matricula m
INNER JOIN alumno a ON m.id_alumno = a.id_alumno
INNER JOIN curso c ON m.id_curso = c.id_curso
WHERE a.ciudad IN ('Sevilla', 'Córdoba') AND m.nota_final >= 5
ORDER BY m.nota_final DESC;
