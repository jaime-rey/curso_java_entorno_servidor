-- SCRIPT DE PARTIDA DEL DÍA 17: crea la biblioteca desde cero con datos de prueba
-- Puedes ejecutarlo todas las veces que quieras: siempre deja los mismos datos
-- Si la base de datos ya existe (del Día 16 o de otra prueba), la borramos entera
DROP DATABASE IF EXISTS biblioteca;
-- La creamos de nuevo, vacía
CREATE DATABASE biblioteca;
-- Le decimos a MySQL que, a partir de aquí, trabajamos dentro de ella
USE biblioteca;

-- TABLA libro: una fila por cada libro
CREATE TABLE libro (
    -- Número del libro. PRIMARY KEY = no se puede repetir
    id_libro INT PRIMARY KEY,
    -- Texto de hasta 100 letras. NOT NULL = obligatorio
    titulo VARCHAR(100) NOT NULL,
    autor VARCHAR(80) NOT NULL,
    -- TRUE si está en la estantería, FALSE si está prestado
    disponible BOOLEAN NOT NULL DEFAULT TRUE
);

-- TABLA usuario: una fila por cada socio de la biblioteca
CREATE TABLE usuario (
    -- Número de socio (no se repite)
    id_usuario INT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    email VARCHAR(100) NOT NULL
);

-- TABLA prestamo: apunta QUÉ libro se ha llevado QUÉ socio y CUÁNDO
CREATE TABLE prestamo (
    -- Número del préstamo
    id_prestamo INT PRIMARY KEY,
    -- Qué libro (solo guardamos su número)
    id_libro INT NOT NULL,
    -- Qué socio (solo guardamos su número)
    id_usuario INT NOT NULL,
    -- Fecha con el formato 'año-mes-día'
    fecha_prestamo DATE NOT NULL,
    -- NULL significa que el préstamo sigue activo; al devolverlo se guarda la fecha
    fecha_devolucion DATE NULL,
    -- Claves foráneas: solo se pueden poner números de libros y de socios que
    -- existan
    FOREIGN KEY (id_libro) REFERENCES libro (id_libro),
    FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    INDEX idx_prestamo_libro_devolucion (id_libro, fecha_devolucion)
);

-- 6 libros. Los que están prestados (1, 2, 4 y 6) tienen disponible = FALSE
INSERT INTO libro (id_libro, titulo, autor, disponible) VALUES
    (1, 'Java desde cero', 'Ana López', FALSE),
    (2, 'Aprende SQL desde cero', 'María Pérez', FALSE),
    (3, 'Node.js para principiantes', 'Carlos Ruiz', TRUE),
    (4, 'Bases de datos fáciles', 'Ana López', FALSE),
    (5, 'HTML y CSS paso a paso', 'Laura Martín', TRUE),
    (6, 'Algoritmos para todos', 'Carlos Ruiz', FALSE);

-- 4 socios. Diego (el 4) todavía no se ha llevado ningún libro
INSERT INTO usuario (id_usuario, nombre, email) VALUES
    (1, 'Laura Gómez', 'laura@correo.com'),
    (2, 'Pedro Sánchez', 'pedro@correo.com'),
    (3, 'Ana Torres', 'ana@correo.com'),
    (4, 'Diego Ramos', 'diego@correo.com');

-- 4 préstamos: (número de préstamo, libro, socio, fecha)
-- Por ejemplo, el primero dice: «el libro 1 se lo llevó el socio 1 el 11 de
-- noviembre»
INSERT INTO prestamo (id_prestamo, id_libro, id_usuario, fecha_prestamo) VALUES
    (1, 1, 1, '2026-11-11'),
    (2, 2, 3, '2026-11-14'),
    (3, 4, 1, '2026-11-20'),
    (4, 6, 2, '2026-11-25');
