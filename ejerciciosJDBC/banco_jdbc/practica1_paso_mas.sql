-- Práctica 1 · Un paso más (Día 23)
-- Sigue con la tabla tal como la dejaste (con la alfombrilla)

USE tienda_objetos;

-- a) Dos productos en un solo INSERT: cada fila entre paréntesis, separadas por comas
INSERT INTO producto (nombre, precio, stock)
VALUES ('Webcam Full HD', 49.90, 12),
       ('Hub USB-C 7 puertos', 34.90, 18);

-- Les tocan el 6 y el 7
SELECT id_producto, nombre, precio, stock FROM producto;

-- b) Borramos la alfombrilla (la 5) y metemos un producto más
DELETE FROM producto WHERE id_producto = 5;

INSERT INTO producto (nombre, precio, stock)
VALUES ('Soporte para portátil', 27.00, 10);

-- Le toca el 8, no el 5: AUTO_INCREMENT nunca reutiliza un número
SELECT id_producto, nombre, precio, stock FROM producto;

-- c) El «ticket del guardarropa»: el último número que ha puesto MySQL en esta conexión
SELECT LAST_INSERT_ID();
