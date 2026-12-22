-- Apartado 1.1: borrar la base de datos si existe, crearla y seleccionarla.
DROP DATABASE IF EXISTS biblioteca_eval; -- ATENCIÓN: borra la base y todos sus datos.
CREATE DATABASE biblioteca_eval CHARACTER SET utf8mb4;
USE biblioteca_eval;

-- Apartado 1.2: tabla de libros.
CREATE TABLE libro (
    id_libro INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    autor VARCHAR(80) NOT NULL,
    precio DECIMAL(6,2) NOT NULL, -- precio de reposición
    disponible BOOLEAN NOT NULL DEFAULT TRUE
);

-- Apartado 1.3: tabla de socios.
CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    ciudad VARCHAR(50) NOT NULL
);

-- Apartado 1.4: tabla de préstamos (une cada libro con el socio que se lo lleva).
CREATE TABLE prestamo (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    id_libro INT NOT NULL,
    id_socio INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion DATE NULL, -- NULL mientras el libro no se devuelve
    FOREIGN KEY (id_libro) REFERENCES libro(id_libro),
    FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
);

-- Apartado 1.5: los tres primeros libros, indicando si están disponibles.
INSERT INTO libro (titulo, autor, precio, disponible) VALUES
    ('Java desde Cero', 'Ana López', 24.90, TRUE),
    ('MySQL Práctico', 'Carlos Ruiz', 19.50, TRUE),
    ('Servidores con Node.js', 'Elena Gómez', 29.00, FALSE);

-- Los dos últimos, sin indicar disponible: se aplica el DEFAULT TRUE.
INSERT INTO libro (titulo, autor, precio) VALUES
    ('Java Avanzado', 'Ana López', 34.90),
    ('HTML y CSS Fácil', 'Marta Sanz', 15.00);

-- Apartado 1.6: insertar los tres socios.
INSERT INTO socio (nombre, email, ciudad) VALUES
    ('Laura Gil', 'laura@correo.es', 'Sevilla'),
    ('Pedro Ramos', 'pedro@correo.es', 'Málaga'),
    ('Sofía Vega', 'sofia@correo.es', 'Cádiz');

-- Insertar los tres préstamos (el 1 y el 3 siguen sin devolver).
INSERT INTO prestamo (id_libro, id_socio, fecha_prestamo, fecha_devolucion) VALUES
    (3, 1, '2026-12-01', NULL),
    (1, 2, '2026-12-02', '2026-12-10'),
    (5, 2, '2026-12-12', NULL);

-- El préstamo 3 no se ha devuelto: el libro 5 pasa a no disponible.
UPDATE libro SET disponible = FALSE WHERE id_libro = 5;

-- Comprobación final: contenido de las tres tablas.
SELECT * FROM libro;
SELECT * FROM socio;
SELECT * FROM prestamo;
