-- Script de creación de la base de datos tiendajdbc.
-- IMPORTANTE: borra la base entera si existe. Pensado para ejecutarse en un entorno de desarrollo.

DROP DATABASE IF EXISTS tiendajdbc;

CREATE DATABASE tiendajdbc
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tiendajdbc;

CREATE TABLE producto (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100)   NOT NULL,
    precio      DECIMAL(10, 2) NOT NULL,
    stock       INT            NOT NULL DEFAULT 0
);

INSERT INTO producto (nombre, precio, stock) VALUES
    ('Teclado Mecánico RGB',    59.95, 15),
    ('Ratón Inalámbrico',       29.50, 30),
    ('Monitor IPS 27 pulgadas', 219.00, 8),
    ('Alfombrilla XL',          44.90,  0);
