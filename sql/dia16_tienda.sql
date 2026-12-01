-- =====================================================================
-- DÍA 16 · EJERCICIOS: el mini ERP de la tienda (Día 14) pasado a tablas
-- Ejecutar POR PARTES y EN ORDEN: cada ejercicio parte del anterior.
-- Las sentencias que dan error a propósito están COMENTADAS: para
-- probarlas, selecciona el texto sin los "-- " y ejecútalo.
--
-- Convención de nombres: cada columna lleva el nombre de su tabla
-- (nombre_producto, nombre_cliente...), así ningún nombre se repite.
-- La única excepción son las claves foráneas, que se llaman IGUAL que
-- la clave primaria a la que apuntan (id_cliente, numero_pedido,
-- codigo_producto): así se ve a simple vista qué tablas conectan.
-- =====================================================================


-- ---------------------------------------------------------------------
-- EJERCICIO 1 · La base de datos de la tienda
-- ---------------------------------------------------------------------
-- Si ya existe (por ejecutar el script otra vez), la borramos
DROP DATABASE IF EXISTS tienda;
CREATE DATABASE tienda;
USE tienda;

CREATE TABLE producto (
    -- CHAR(3): exactamente 3 caracteres, como 'P01'
    codigo_producto CHAR(3) PRIMARY KEY,
    nombre_producto VARCHAR(80) NOT NULL,
    -- DECIMAL para dinero: 8 cifras, 2 de ellas decimales
    precio_producto DECIMAL(8, 2) NOT NULL,
    stock_producto INT NOT NULL
);

SHOW TABLES;


-- ---------------------------------------------------------------------
-- EJERCICIO 2 · El catálogo del mini ERP (un solo INSERT)
-- ---------------------------------------------------------------------
INSERT INTO producto (codigo_producto, nombre_producto, precio_producto, stock_producto) VALUES
    ('P01', 'Teclado', 25.00, 10),
    ('P02', 'Ratón', 12.50, 3),
    ('P03', 'Monitor', 150.00, 2),
    ('P04', 'Webcam', 45.90, 0);

SELECT * FROM producto;


-- ---------------------------------------------------------------------
-- EJERCICIO 3 · Tres consultas
-- ---------------------------------------------------------------------
-- a) Nombre y precio de todos los productos
SELECT nombre_producto, precio_producto FROM producto;

-- b) Código y nombre de los productos agotados (stock 0)
SELECT codigo_producto, nombre_producto FROM producto WHERE stock_producto = 0;

-- c) Nombre y precio de los productos caros (más de 100 €, como esCaro())
SELECT nombre_producto, precio_producto FROM producto WHERE precio_producto > 100;


-- ---------------------------------------------------------------------
-- EJERCICIO 4 · Los clientes
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente INT PRIMARY KEY,
    nombre_cliente VARCHAR(80) NOT NULL,
    email_cliente VARCHAR(100) NOT NULL,
    -- TRUE = cliente activo, FALSE = dado de baja
    activo_cliente BOOLEAN
);

INSERT INTO cliente (id_cliente, nombre_cliente, email_cliente, activo_cliente) VALUES
    (1, 'Lucía Gómez', 'lucia@correo.com', TRUE),
    (2, 'Jorge Martín', 'jorge@correo.com', TRUE),
    (3, 'Sara Ruiz', 'sara@correo.com', FALSE);

-- Solo los clientes activos
SELECT nombre_cliente, email_cliente FROM cliente WHERE activo_cliente = TRUE;


-- ---------------------------------------------------------------------
-- EJERCICIO 5 · Los pedidos y su clave foránea
-- ---------------------------------------------------------------------
-- Se crea después de 'cliente' porque su clave foránea apunta a ella
CREATE TABLE pedido (
    numero_pedido INT PRIMARY KEY,
    -- Clave foránea: mismo nombre que la clave primaria de 'cliente'
    id_cliente INT NOT NULL,
    fecha_pedido DATE NOT NULL,
    total_pedido DECIMAL(8, 2) NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
);

-- Pedido 1 de Lucía (cliente 1)
INSERT INTO pedido (numero_pedido, id_cliente, fecha_pedido, total_pedido)
VALUES (1, 1, '2026-11-30', 200.00);

SELECT * FROM pedido;

-- Pedido 2 para el cliente 99 (FALLA A PROPÓSITO):
-- INSERT INTO pedido (numero_pedido, id_cliente, fecha_pedido, total_pedido)
-- VALUES (2, 99, '2026-11-30', 50.00);
--
-- Error Code: 1452. Cannot add or update a child row: a foreign key
-- constraint fails (`tienda`.`pedido`, CONSTRAINT `pedido_ibfk_1`
-- FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`))
--
-- ¿Por qué? id_cliente es clave foránea a cliente: MySQL solo deja
-- guardar números de cliente que existan en la tabla cliente, y el 99
-- no existe. Así no hay pedidos "huérfanos" sin cliente.


-- ---------------------------------------------------------------------
-- EJERCICIO 6 · Las líneas del pedido (como la clase LineaPedido)
-- ---------------------------------------------------------------------
CREATE TABLE linea_pedido (
    id_linea_pedido INT PRIMARY KEY,
    -- Claves foráneas: mismo nombre que las claves primarias a las que apuntan
    numero_pedido INT NOT NULL,
    codigo_producto CHAR(3) NOT NULL,
    cantidad_linea_pedido INT NOT NULL,
    -- Cada línea pertenece a un pedido que existe...
    FOREIGN KEY (numero_pedido) REFERENCES pedido (numero_pedido),
    -- ...y es de un producto que existe
    FOREIGN KEY (codigo_producto) REFERENCES producto (codigo_producto)
);

-- Pedido 1: 2 teclados (P01) y 1 monitor (P03)
-- (2 x 25.00 + 1 x 150.00 = 200.00, el total del pedido)
INSERT INTO linea_pedido (id_linea_pedido, numero_pedido, codigo_producto, cantidad_linea_pedido) VALUES
    (1, 1, 'P01', 2),
    (2, 1, 'P03', 1);

-- Solo las líneas del pedido 1
SELECT * FROM linea_pedido WHERE numero_pedido = 1;


-- ---------------------------------------------------------------------
-- EJERCICIO 7 · Actualizar el stock tras la venta
-- ---------------------------------------------------------------------
-- stock = stock - 2: resta 2 a lo que ya había (10 -> 8)
UPDATE producto SET stock_producto = stock_producto - 2 WHERE codigo_producto = 'P01';
-- Monitor: 2 -> 1
UPDATE producto SET stock_producto = stock_producto - 1 WHERE codigo_producto = 'P03';
-- Webcam: llegan unidades nuevas, 0 -> 5
UPDATE producto SET stock_producto = 5 WHERE codigo_producto = 'P04';

SELECT codigo_producto, nombre_producto, stock_producto FROM producto;
-- Resultado: P01 Teclado 8 · P02 Ratón 3 · P03 Monitor 1 · P04 Webcam 5


-- ---------------------------------------------------------------------
-- EJERCICIO 8 · Dar de baja clientes
-- ---------------------------------------------------------------------
-- a) Sara no tiene pedidos: se puede borrar sin problema
DELETE FROM cliente WHERE id_cliente = 3;

-- b) Baja lógica de Jorge: no se borra, se marca como no activo
UPDATE cliente SET activo_cliente = FALSE WHERE id_cliente = 2;

SELECT * FROM cliente;

-- c) Intentar borrar a Lucía (FALLA A PROPÓSITO):
-- DELETE FROM cliente WHERE id_cliente = 1;
--
-- Error Code: 1451. Cannot delete or update a parent row: a foreign key
-- constraint fails (`tienda`.`pedido`, CONSTRAINT `pedido_ibfk_1`
-- FOREIGN KEY (`id_cliente`) REFERENCES `cliente` (`id_cliente`))
--
-- ¿Por qué? Lucía es la fila "padre" del pedido 1: el pedido guarda su
-- id_cliente. Si MySQL la borrara, el pedido 1 apuntaría a un cliente
-- que ya no existe, así que lo impide.


-- ---------------------------------------------------------------------
-- EJERCICIO 9 · Cazar errores (proveedor_con_errores.sql)
-- ---------------------------------------------------------------------
-- Script original del manual con sus 4 errores (comentado, sin tocar):
--
-- CREATE TABLE proveedor (
--     id_proveedor INT PRIMARY KEY
--     nombre VARCHAR(80) NOT NULL,
--     telefono CHAR(9)
-- );
-- INSERT INTO proveedor VALUES (1, 'Teclados SL', '911223344');
-- INSERT INTO proveedor VALUES (1, 'Pantallas SA', '933445566');
-- INSERT INTO proveedor VALUES (3, 'Cables y Más');
-- UPDATE proveedor SET telefono = '900000000';
--
-- Error 1 -> 1064 (syntax error ... near 'nombre VARCHAR(80) NOT NULL')
--   Falta la coma después de PRIMARY KEY. MySQL señala el texto
--   siguiente al fallo: el error está justo ANTES de 'nombre'.
-- Error 2 -> 1062 (Duplicate entry '1' for key 'proveedor.PRIMARY')
--   Se repite la clave primaria 1. Pantallas SA debe ser el 2.
-- Error 3 -> 1136 (Column count doesn't match value count at row 1)
--   La tabla tiene 3 columnas y solo se dan 2 valores. Se indican las
--   columnas en el INSERT (el teléfono queda NULL, se permite).
-- Error 4 -> 1175 (safe update mode) en Workbench: UPDATE sin WHERE.
--   ¡OJO! La extensión de VS Code NO tiene modo seguro: allí no da error
--   y cambia el teléfono de TODOS los proveedores. Se añade el WHERE.

-- Versión corregida (con la convención de nombres del script):
CREATE TABLE proveedor (
    id_proveedor INT PRIMARY KEY,
    nombre_proveedor VARCHAR(80) NOT NULL,
    telefono_proveedor CHAR(9)
);

INSERT INTO proveedor VALUES (1, 'Teclados SL', '911223344');
INSERT INTO proveedor VALUES (2, 'Pantallas SA', '933445566');
INSERT INTO proveedor (id_proveedor, nombre_proveedor) VALUES (3, 'Cables y Más');
UPDATE proveedor SET telefono_proveedor = '900000000' WHERE id_proveedor = 3;

SELECT * FROM proveedor;
