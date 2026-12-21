-- SQLBook: Code
-- Script de creación de la base de datos tiendajdbc.
-- IMPORTANTE: borra la base entera si existe. Pensado para ejecutarse en un entorno de desarrollo.

DROP DATABASE IF EXISTS tiendajdbc;

CREATE DATABASE tiendajdbc
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tiendajdbc;

-- tipo_iva: el porcentaje que le corresponde por ley a este producto.
-- En España: 21 (general), 10 (reducido), 4 (superreducido) o 0 (exento).
CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100)   NOT NULL,
    precio      DECIMAL(10, 2) NOT NULL,
    stock       INT            NOT NULL DEFAULT 0,
    tipo_iva    DECIMAL(4, 2)  NOT NULL DEFAULT 21.00
);

INSERT INTO producto (nombre, precio, stock, tipo_iva) VALUES
    ('Teclado Mecánico RGB',    59.95, 15, 21.00),
    ('Ratón Inalámbrico',       29.50, 30, 21.00),
    ('Monitor IPS 27 pulgadas', 219.00, 8, 21.00),
    ('Alfombrilla XL',          44.90,  0, 21.00);

-- dni: NIF del cliente. DNI (8 dígitos + letra) o NIE (X/Y/Z + 7 dígitos + letra).
-- Es obligatorio en toda factura por encima de 400 € (Reglamento de Facturación).
CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    dni        VARCHAR(12)  NOT NULL UNIQUE,
    email      VARCHAR(150) NOT NULL UNIQUE,
    telefono   VARCHAR(20)
);

INSERT INTO cliente (nombre, dni, email, telefono) VALUES
    ('Lucía Hernández', '12345678Z', 'lucia@example.com', '600111222'),
    ('Mario Pérez',     '87654321X', 'mario@example.com', '600333444'),
    ('Chloé Dubois',    'X1234567L', 'chloe@example.com', NULL);

-- La cabecera de la factura: quién compra, cuándo y el total ya calculado.
CREATE TABLE factura (
    id_factura INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT            NOT NULL,
    fecha      DATE           NOT NULL,
    total      DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
);

-- Las líneas: qué producto, cuántas unidades, a qué precio y con qué IVA se vendió.
-- precio_unitario y tipo_iva se COPIAN en el momento de la venta: si mañana cambia
-- el precio del producto o el Gobierno sube un tipo de IVA, la factura antigua
-- tiene que seguir diciendo lo mismo.
CREATE TABLE linea_factura (
    id_linea        INT AUTO_INCREMENT PRIMARY KEY,
    id_factura      INT            NOT NULL,
    id_producto     INT            NOT NULL,
    cantidad        INT            NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    tipo_iva        DECIMAL(4, 2)  NOT NULL,
    FOREIGN KEY (id_factura)  REFERENCES factura(id_factura),
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
);

-- Una factura de ejemplo para Lucía: 2 ratones y 1 teclado (todo al 21%).
-- El stock de arriba ya tiene descontadas esas unidades.
INSERT INTO factura (id_cliente, fecha, total) VALUES
    (1, '2026-12-01', 143.93);

INSERT INTO linea_factura (id_factura, id_producto, cantidad, precio_unitario, tipo_iva) VALUES
    (1, 2, 2, 29.50, 21.00),
    (1, 1, 1, 59.95, 21.00);

-- SQLBook: Code
SELECT * FROM producto;
SELECT * FROM cliente;
SELECT * FROM factura;
SELECT * FROM linea_factura;