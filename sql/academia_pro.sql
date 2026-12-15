-- SQLBook: Code
-- Active: 1795011690827@@127.0.0.1@3307@prueba_restricciones
-- Active: 1795011690827@@127.0.0.1@3307@prueba_restricciones
-- ATENCIÓN: este script borra academia_pro y todos sus datos si ya existe.
-- Ejecútalo solo cuando quieras crear la base desde cero y tengas copia de seguridad.
DROP DATABASE IF EXISTS academia_pro;
CREATE DATABASE academia_pro;
USE academia_pro;

-- TABLA 1: los alumnos
CREATE TABLE alumno (
    -- Número automático
    id_alumno INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    ciudad VARCHAR(50) NOT NULL,
    -- No puede haber dos alumnos con el mismo correo
    email VARCHAR(100) NOT NULL UNIQUE,
    -- Si no se dice nada, el alumno está activo
    activo BOOLEAN DEFAULT TRUE
);

-- TABLA 2: los cursos
CREATE TABLE curso (
    -- Número automático
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    -- No puede haber dos cursos con el mismo título
    titulo VARCHAR(100) NOT NULL UNIQUE,
    horas INT NOT NULL,
    precio DECIMAL(8,2) NOT NULL
);

-- TABLA 3 (INTERMEDIA): une alumnos y cursos. Cada fila = una matrícula
CREATE TABLE matricula (
    id_matricula INT AUTO_INCREMENT PRIMARY KEY,
    -- Qué alumno (clave foránea)
    id_alumno INT NOT NULL,
    -- En qué curso (clave foránea)
    id_curso INT NOT NULL,
    -- Dato propio de la matrícula
    fecha_matricula DATE NOT NULL,
    -- NULL mientras el alumno no tiene nota
    nota_final DECIMAL(4,2) DEFAULT NULL,
    FOREIGN KEY (id_alumno) REFERENCES alumno(id_alumno),
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso),
    -- UNIQUE de DOS columnas: la PAREJA alumno-curso no se puede repetir
    UNIQUE (id_alumno, id_curso)
);

-- 5 alumnos. Sofía (la 5) se queda SIN matrículas, para probar LEFT JOIN
INSERT INTO alumno (nombre, ciudad, email) VALUES
    ('Ana López', 'Sevilla', 'ana@mail.com'),
    ('Carlos Ruiz', 'Málaga', 'carlos@mail.com'),
    ('Elena Gómez', 'Sevilla', 'elena@mail.com'),
    ('David Martín', 'Córdoba', 'david@mail.com'),
    ('Sofía Pérez', 'Cádiz', 'sofia@mail.com');

-- 4 cursos. Docker Básico (el 4) se queda SIN alumnos
INSERT INTO curso (titulo, horas, precio) VALUES
    ('Java desde Cero', 90, 250.00),
    ('Bases de Datos MySQL', 60, 180.00),
    ('Node.js y Servidores HTTP', 80, 320.00),
    ('Docker Básico', 30, 120.00);

-- 6 matrículas: (alumno, curso, fecha, nota)
-- La primera dice: el alumno 1 (Ana) está en el curso 1 (Java) y ha sacado un 8,50
INSERT INTO matricula (id_alumno, id_curso, fecha_matricula, nota_final) VALUES
    (1, 1, '2026-10-01', 8.50),
    (1, 2, '2026-10-05', 9.00),
    (2, 1, '2026-10-02', 6.00),
    (2, 3, '2026-10-10', 7.50),
    (3, 2, '2026-10-06', 4.50),
    (4, 3, '2026-10-12', 9.50);
