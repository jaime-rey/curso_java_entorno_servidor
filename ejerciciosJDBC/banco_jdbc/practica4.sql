-- SQLBook: Code
-- Active: 1795011690827@@127.0.0.1@3307@banco_jdbc
-- Active: 1795011690827@@127.0.0.1@3307@banco_jdbc
-- PRÁCTICA 4 (Día 22): una transacción escrita a mano en Workbench
-- Ejecuta cada línea por separado con Ctrl + Enter (el rayo con cursor)
-- Antes, ejecuta banco_jdbc.sql para tener las cuentas de partida

USE banco_jdbc;

-- a) EMPIEZA la transacción: lo que venga ahora queda «a lápiz»
START TRANSACTION;

-- Ana pierde 100 € (de momento, solo a lápiz)
UPDATE cuenta SET saldo = saldo - 100 WHERE id_cuenta = 1;

-- Ana tiene 100 € menos, pero todavía no es definitivo
SELECT id_cuenta, titular, saldo FROM cuenta;

-- b) Nos arrepentimos: DESHACEMOS todo lo de la transacción
ROLLBACK;

-- Ana vuelve a tener lo que tenía al principio
SELECT id_cuenta, titular, saldo FROM cuenta;

-- c) La transferencia completa de 100 € de Ana a Carlos, esta vez confirmada
START TRANSACTION;

UPDATE cuenta SET saldo = saldo - 100 WHERE id_cuenta = 1;

UPDATE cuenta SET saldo = saldo + 100 WHERE id_cuenta = 2;

-- COMMIT: ahora sí, los dos cambios quedan guardados de verdad
COMMIT;

SELECT id_cuenta, titular, saldo FROM cuenta;
