-- SQLBook: Code
-- Alumnos, nota media e ingresos de CADA curso (también Docker, con 0)
SELECT
c.titulo AS curso,
-- Cuenta matrículas: 0 en Docker
COUNT(m.id_matricula) AS alumnos,
-- En Docker sale NULL: no hay notas
ROUND(AVG(m.nota_final), 2) AS nota_media,
-- Alumnos por precio del curso
COUNT(m.id_matricula) * c.precio AS ingresos
-- LEFT JOIN desde curso: salen TODOS los cursos, tengan alumnos o no
FROM curso c
LEFT JOIN matricula m ON c.id_curso = m.id_curso
-- c.precio también va en el GROUP BY porque se usa en el cálculo de ingresos
GROUP BY c.id_curso, c.titulo, c.precio
ORDER BY ingresos DESC;

SELECT a.nombre, SUM(c.precio) AS total_pagado
FROM alumno a
INNER JOIN matricula m ON a.id_alumno = m.id_alumno
INNER JOIN curso c ON m.id_curso = c.id_curso
GROUP BY a.id_alumno, a.nombre
ORDER BY total_pagado DESC;

SELECT a.nombre, COUNT(*) AS cursos, SUM(c.precio) AS total_pagado,
ROUND(AVG(m.nota_final), 2) AS nota_media
FROM alumno a
INNER JOIN matricula m ON a.id_alumno = m.id_alumno
INNER JOIN curso c ON m.id_curso = c.id_curso
GROUP BY a.id_alumno, a.nombre
HAVING total_pagado > 180
ORDER BY total_pagado DESC;
-- SQLBook: Code
SELECT * FROM matricula;
SELECT * FROM alumno;
SELECT * FROM curso;