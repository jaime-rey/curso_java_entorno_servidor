-- Práctica 1 (Día 23): ¿qué número le pone MySQL a un producto nuevo?
-- Antes, ejecuta tienda_objetos.sql para tener los 4 productos de partida

USE tienda_objetos;

-- No escribimos id_producto: lo elige MySQL (AUTO_INCREMENT)
INSERT INTO producto (nombre, precio, stock)
VALUES ('Alfombrilla Gaming XL', 18.50, 25);

-- Le ha tocado el 5: el siguiente al último
SELECT id_producto, nombre, precio, stock FROM producto;
