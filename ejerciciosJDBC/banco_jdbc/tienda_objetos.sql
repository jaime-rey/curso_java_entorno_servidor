-- SQLBook: Code
-- Active: 1795011690827@@127.0.0.1@3307@tienda_objetos
-- Active: 1795011690827@@127.0.0.1@3307@tienda_objetos
-- SCRIPT DEL DÍA 23: la tienda para practicar el paso de filas a objetos
-- Puedes ejecutarlo todas las veces que quieras: siempre deja los mismos 4 productos

-- Si la base de datos ya existe (de otra prueba), la borramos entera
DROP DATABASE IF EXISTS tienda_objetos;

-- La creamos de nuevo, vacía
CREATE DATABASE tienda_objetos;

-- A partir de aquí trabajamos dentro de ella
USE tienda_objetos;

-- TABLA producto: cada columna será un atributo de la clase Producto.java
CREATE TABLE producto (
    -- Número automático: MySQL pone 1, 2, 3... él solo (Día 19)
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    -- Nombre del producto (obligatorio)
    nombre VARCHAR(80) NOT NULL,
    -- Precio con los céntimos exactos
    precio DECIMAL(8,2) NOT NULL,
    -- Unidades que quedan en el almacén
    stock INT NOT NULL
);

-- 4 productos. No escribimos id_producto: lo pone MySQL (1, 2, 3 y 4)
INSERT INTO producto (nombre, precio, stock) VALUES
    ('Teclado Mecánico RGB', 59.95, 15),
    ('Ratón Inalámbrico Pro', 29.50, 30),
    ('Monitor IPS 27 pulgadas', 219.00, 8),
    ('Auriculares USB Studio', 44.90, 20);

-- Comprobamos los productos y sus números
SELECT id_producto, nombre, precio, stock FROM producto;



-- SQLBook: Code
INSERT INTO producto (nombre, precio, stock) VALUES
('ALfombrilla Gaming XL', 18.50,25);
-- SQLBook: Code
INSERT INTO producto (nombre, precio, stock) VALUES
('Webcam Full HD', 49.90, 12),
('Hub USB-C 7 puertos', 34.90, 18);
-- SQLBook: Code
INSERT INTO producto (nombre, precio, stock) VALUES
('Soporte para portátil', 27.00, 10);