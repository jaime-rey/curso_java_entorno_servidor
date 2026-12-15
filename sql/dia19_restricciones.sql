-- SQLBook: Code
-- Active: 1795011690827@@127.0.0.1@3307@prueba_restricciones
-- Día 19: AUTO_INCREMENT, UNIQUE y DEFAULT
-- Base de datos de prueba SOLO para este apartado (si ya existe, la borramos)
DROP DATABASE IF EXISTS prueba_restricciones;
CREATE DATABASE prueba_restricciones;
USE prueba_restricciones;

-- Tabla alumno con las 3 restricciones nuevas
CREATE TABLE alumno (
    -- AUTO_INCREMENT: MySQL pone el número él solo (1, 2, 3...)
    id_alumno INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    -- UNIQUE: prohibido que dos alumnos tengan el mismo correo
    email VARCHAR(100) NOT NULL UNIQUE,
    -- DEFAULT TRUE: si no decimos nada al insertar, vale TRUE
    activo BOOLEAN DEFAULT TRUE
);

-- Ya NO escribimos id_alumno (lo pone AUTO_INCREMENT) ni activo (lo pone DEFAULT)
INSERT INTO alumno (nombre, email) VALUES ('Ana Torres', 'ana@academia.es');
INSERT INTO alumno (nombre, email) VALUES ('Luis Vera', 'luis@academia.es');

-- Miramos lo que ha rellenado MySQL por su cuenta
SELECT * FROM alumno;

-- UNIQUE: ejecutar por separado para ver el error 1062.
-- INSERT INTO alumno (nombre, email) VALUES ('Ana Bis', 'ana@academia.es');

-- AHORA TÚ · Práctica 1: un alumno que todavía no ha empezado
-- Sigue sin escribir id_alumno, pero esta vez sí escribimos activo
INSERT INTO alumno (nombre, email, activo) VALUES ('Pablo Ruiz', 'pablo@academia.es', FALSE);
SELECT * FROM alumno;

-- AHORA TÚ · Práctica 1, un paso más
-- a) Nombre y email de los alumnos que todavía no han empezado
SELECT nombre, email FROM alumno WHERE activo = FALSE;

-- b) Cuántos alumnos hay de cada tipo, con los activos primero
SELECT activo, COUNT(*) AS total FROM alumno GROUP BY activo ORDER BY activo DESC;

-- Un número automático no se reutiliza al borrar una fila.
-- ROLLBACK recupera los datos, pero no reinicia el contador AUTO_INCREMENT.
START TRANSACTION;
DELETE FROM alumno WHERE email = 'luis@academia.es';
INSERT INTO alumno (nombre, email) VALUES ('Marta Gil', 'marta@academia.es');
SELECT * FROM alumno;
ROLLBACK;

-- AHORA TÚ · Práctica 2: tu propia tabla con las 3 reglas
CREATE TABLE curso_prueba (
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL UNIQUE,
    horas INT DEFAULT 20
);
INSERT INTO curso_prueba (titulo, horas) VALUES ('Java desde Cero', 90);
INSERT INTO curso_prueba (titulo) VALUES ('Git en una tarde');
SELECT * FROM curso_prueba;
-- Repetir 'Java desde Cero' da el error 1062 (Duplicate entry). Lo dejamos comentado para que el script no se detenga:
-- INSERT INTO curso_prueba (titulo, horas) VALUES ('Java desde Cero', 90);

-- AHORA TÚ · Práctica 2, un paso más
-- a) Dos cursos en un solo INSERT
INSERT INTO curso_prueba (titulo, horas) VALUES
('Docker en 2 días', 16),
('SQL Express', 12);
SELECT * FROM curso_prueba;

-- b) Cambiar 'Git en una tarde' a 4 horas (con WHERE)
UPDATE curso_prueba SET horas = 4 WHERE titulo = 'Git en una tarde';

-- c) Título y horas de los cursos de menos de 20 horas, del más corto al más largo
SELECT titulo, horas FROM curso_prueba WHERE horas < 20 ORDER BY horas ASC;

SELECT * FROM curso_prueba;