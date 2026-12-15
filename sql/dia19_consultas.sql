-- SQLBook: Code
-- Active: 1796113580721@@127.0.0.1@3306@academia_pro
-- Día 19: prácticas 4 a 7 y ejercicios finales.
-- Consultas de lectura; no modifican datos.
USE academia_pro;

-- Matrículas: alumno, ciudad, curso y nota.
SELECT a.nombre AS alumno, a.ciudad, c.titulo AS curso,
       m.fecha_matricula, m.nota_final
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
ORDER BY a.nombre, m.nota_final DESC;

-- Práctica 4: todas las notas de Sevilla, incluidas las suspensas.
SELECT a.nombre, c.titulo, m.nota_final
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
WHERE a.ciudad = 'Sevilla'
ORDER BY m.nota_final DESC;

-- Todos los alumnos, incluso sin matrícula.
SELECT a.nombre, c.titulo AS curso, m.nota_final
FROM alumno a
LEFT JOIN matricula m ON m.id_alumno = a.id_alumno
LEFT JOIN curso c ON c.id_curso = m.id_curso
ORDER BY a.nombre, c.titulo;

-- Todos los cursos, alumnos matriculados y nota media.
SELECT c.titulo, COUNT(m.id_matricula) AS alumnos,
       ROUND(AVG(m.nota_final), 2) AS nota_media
FROM curso c LEFT JOIN matricula m ON m.id_curso = c.id_curso
GROUP BY c.id_curso, c.titulo
ORDER BY alumnos DESC, c.titulo;

-- Cursos con al menos dos alumnos.
SELECT c.titulo, COUNT(m.id_matricula) AS alumnos
FROM curso c JOIN matricula m ON m.id_curso = c.id_curso
GROUP BY c.id_curso, c.titulo
HAVING COUNT(m.id_matricula) >= 2
ORDER BY alumnos DESC, c.titulo;

-- Subconsultas: cursos más caros que la media y el máximo.
SELECT titulo, precio FROM curso
WHERE precio > (SELECT AVG(precio) FROM curso)
ORDER BY precio DESC;

SELECT titulo, precio FROM curso
WHERE precio = (SELECT MAX(precio) FROM curso);

-- Alumnos con sobresaliente y alumnos con algún suspenso: IN.
SELECT nombre, ciudad FROM alumno
WHERE id_alumno IN (SELECT id_alumno FROM matricula WHERE nota_final >= 9);

SELECT nombre, ciudad FROM alumno
WHERE id_alumno IN (SELECT id_alumno FROM matricula WHERE nota_final < 5);

-- La consulta de sobresalientes también se puede expresar con JOIN.
SELECT DISTINCT a.nombre, a.ciudad
FROM alumno a JOIN matricula m ON m.id_alumno = a.id_alumno
WHERE m.nota_final >= 9;

-- Alumnos con matrícula y sin matrícula: IN y NOT IN.
-- id_alumno en matricula es NOT NULL; así NOT IN no queda afectado por NULL.
SELECT nombre FROM alumno
WHERE id_alumno IN (SELECT id_alumno FROM matricula)
ORDER BY nombre;

SELECT nombre, ciudad FROM alumno
WHERE id_alumno NOT IN (SELECT id_alumno FROM matricula)
ORDER BY nombre;

SELECT titulo FROM curso
WHERE id_curso NOT IN (SELECT id_curso FROM matricula)
ORDER BY titulo;

-- Ejercicio final 1: matrículas de alumnos de Sevilla o Málaga.
SELECT a.nombre, a.ciudad, c.titulo as curso, m.nota_final as "nota final"
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
WHERE a.ciudad IN ('Sevilla', 'Málaga')
ORDER BY m.nota_final DESC;

-- 2: ficha de todos con número de cursos y media, incluido quien no tiene notas.
SELECT a.nombre, COUNT(m.id_matricula) AS cursos,
      COALESCE(ROUND(AVG(m.nota_final), 2), 0) AS nota_media
FROM alumno a LEFT JOIN matricula m ON m.id_alumno = a.id_alumno
GROUP BY a.id_alumno, a.nombre
ORDER BY cursos DESC, a.nombre;

-- 3: alumnos y cursos sin matrícula.
SELECT a.nombre, a.email FROM alumno a
LEFT JOIN matricula m ON m.id_alumno = a.id_alumno
WHERE m.id_matricula IS NULL
ORDER BY a.nombre;

SELECT c.titulo, c.precio FROM curso c
LEFT JOIN matricula m ON m.id_curso = c.id_curso
WHERE m.id_matricula IS NULL
ORDER BY c.titulo;

-- 4: cursos con media de notas igual o superior a 7.
SELECT c.titulo, COUNT(m.id_matricula) AS alumnos,
       ROUND(AVG(m.nota_final), 2) AS nota_media
FROM curso c JOIN matricula m ON m.id_curso = c.id_curso
GROUP BY c.id_curso, c.titulo
HAVING AVG(m.nota_final) >= 7
ORDER BY nota_media DESC, c.titulo;

-- 5: cursos de más horas que la media y menos de 300 euros.
SELECT titulo, horas, precio FROM curso
WHERE horas > (SELECT AVG(horas) FROM curso) AND precio < 300
ORDER BY horas DESC;

-- 6: todas las matrículas empatadas en la nota máxima.
SELECT a.nombre, c.titulo, m.nota_final
FROM matricula m
JOIN alumno a ON a.id_alumno = m.id_alumno
JOIN curso c ON c.id_curso = m.id_curso
WHERE m.nota_final = (SELECT MAX(nota_final) FROM matricula)
ORDER BY a.nombre, c.titulo;
