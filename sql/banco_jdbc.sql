-- SQLBook: Code
-- SCRIPT DEL DÍA 22: el banco de prácticas para las transacciones
-- Puedes ejecutarlo todas las veces que quieras: siempre deja las dos cuentas con 500

-- Si la base de datos ya existe (de otra prueba), la borramos entera
DROP DATABASE IF EXISTS banco_jdbc;

-- La creamos de nuevo, vacía
CREATE DATABASE banco_jdbc;

-- A partir de aquí trabajamos dentro de ella
USE banco_jdbc;

-- TABLA cuenta: una fila por cada cuenta del banco
CREATE TABLE cuenta (
    -- Número de la cuenta. PRIMARY KEY = no se puede repetir
    id_cuenta INT PRIMARY KEY,
    -- Nombre del titular (obligatorio)
    titular VARCHAR(80) NOT NULL,
    -- Dinero de la cuenta: DECIMAL(10,2) guarda los céntimos exactos
    saldo DECIMAL(10,2) NOT NULL
);

-- Dos cuentas con 500 cada una
INSERT INTO cuenta (id_cuenta, titular, saldo) VALUES
    (1, 'Ana López', 500.00),
    (2, 'Carlos Ruiz', 500.00);

-- Comprobamos cómo empiezan las cuentas
SELECT id_cuenta, titular, saldo FROM cuenta;
-- cucu bananas
SELECT * FROM cuenta;
