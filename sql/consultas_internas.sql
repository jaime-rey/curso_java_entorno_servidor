-- SQLBook: Code
USE academia_pro;

SELECT titulo, precio
FROM curso
WHERE precio > (SELECT AVG(precio) FROM curso)
ORDER BY precio DESC;
-- SQLBook: Code
SELECT titulo, horas
FROM curso
WHERE horas < (SELECT AVG(horas) FROM curso)
ORDER BY horas;
-- SQLBook: Code
-- Práctica 6 a) Curso más caro
SELECT titulo, precio
FROM curso
WHERE precio = (SELECT MAX(precio) FROM curso);
-- SQLBook: Code
-- Práctica 6 b) Diferencia respecto al precio medio
SELECT titulo,
       precio,
       ROUND(precio - (SELECT AVG(precio) FROM curso), 2) AS diferencia
FROM curso
ORDER BY diferencia DESC;
