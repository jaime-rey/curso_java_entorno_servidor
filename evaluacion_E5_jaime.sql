-- SQLBook: Code
-- Active: 1796113580721@@127.0.0.1@3306@gimnasio_eval
DROP DATABASE IF EXISTS gimnasio_eval; -- ATENCIÓN: borra la base y todos sus datos.

-- Apartado 1.1: crear y seleccionar la base de datos.
CREATE DATABASE gimnasio_eval CHARACTER SET utf8mb4;
USE gimnasio_eval;

-- Apartado 1.2: tabla de socios.
CREATE TABLE socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    ciudad VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    activo BOOLEAN DEFAULT TRUE
);

-- Apartado 1.3: tabla de actividades.
CREATE TABLE actividad (
    id_actividad INT AUTO_INCREMENT PRIMARY KEY,
    nombre_actividad VARCHAR(80) NOT NULL UNIQUE,
    monitor VARCHAR(80) NOT NULL,
    cuota_mensual DECIMAL(6,2) NOT NULL,
    plazas_maximas INT NOT NULL
);

-- Apartado 1.4: tabla intermedia de inscripciones.
CREATE TABLE inscripcion (
    id_inscripcion INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    id_actividad INT NOT NULL,
    fecha_alta DATE NOT NULL,
    FOREIGN KEY (id_socio) REFERENCES socio(id_socio),
    FOREIGN KEY (id_actividad) REFERENCES actividad(id_actividad)
);

-- Apartado 2.1: insertar los cinco socios.
INSERT INTO socio (nombre, ciudad, email) VALUES
    ('Laura Méndez', 'Sevilla', 'laura@gym.es'),
    ('Pedro Navarro', 'Málaga', 'pedro@gym.es'),
    ('Carmen Ortiz', 'Sevilla', 'carmen@gym.es'),
    ('Javier Blanco', 'Cádiz', 'javier@gym.es'),
    ('Raúl Morales', 'Sevilla', 'raul@gym.es');

-- Apartado 2.2: insertar las cuatro actividades.
INSERT INTO actividad (nombre_actividad, monitor, cuota_mensual, plazas_maximas) VALUES
    ('Yoga Integral', 'Elena Ruiz', 35.00, 20),
    ('Spinning Pro', 'Marcos Díaz', 45.50, 25),
    ('Natación Libre', 'Elena Ruiz', 50.00, 15),
    ('Boxeo Fitness', 'Iván Castro', 40.00, 12);

-- Apartado 2.3: insertar las seis inscripciones.
INSERT INTO inscripcion (id_socio, id_actividad, fecha_alta) VALUES
    (1, 1, '2026-11-01'),
    (1, 2, '2026-11-05'),
    (2, 2, '2026-11-02'),
    (2, 3, '2026-11-10'),
    (3, 1, '2026-11-03'),
    (4, 3, '2026-11-12');

-- Apartado 3.1: actualizar y comprobar la cuota de Yoga Integral.
UPDATE actividad SET cuota_mensual = 38.00 WHERE id_actividad = 1;
SELECT nombre_actividad, cuota_mensual FROM actividad WHERE id_actividad = 1;

-- Apartado 3.2: marcar a Raúl como inactivo.
UPDATE socio SET activo = FALSE WHERE id_socio = 5;

-- Apartado 3.3: eliminar solo la inscripción indicada.
DELETE FROM inscripcion WHERE id_inscripcion = 6;

-- Apartado 4.1: actividades con cuota entre 35 y 46 euros.
SELECT nombre_actividad, monitor, cuota_mensual
FROM actividad
WHERE cuota_mensual BETWEEN 35.00 AND 46.00
ORDER BY cuota_mensual DESC;

-- Apartado 4.2: socios cuyo nombre comienza por C o por J.
SELECT nombre, email
FROM socio
WHERE nombre LIKE 'C%' OR nombre LIKE 'J%';

-- Apartado 4.3: las dos actividades con más plazas.
SELECT nombre_actividad, plazas_maximas
FROM actividad
ORDER BY plazas_maximas DESC
LIMIT 2;

-- Apartado 4.4: estadísticas de todas las actividades.
SELECT COUNT(*) AS total_actividades,
       ROUND(AVG(cuota_mensual), 2) AS cuota_media,
       MAX(cuota_mensual) AS cuota_maxima,
       SUM(plazas_maximas) AS total_plazas
FROM actividad;

-- Apartado 4.5: monitores que imparten más de una actividad.
SELECT monitor, COUNT(*) AS total_actividades
FROM actividad
GROUP BY monitor
HAVING COUNT(*) > 1;

-- Apartado 5.1: inscripciones restantes con socio y actividad.
SELECT s.nombre, a.nombre_actividad, a.cuota_mensual, i.fecha_alta
FROM inscripcion i
INNER JOIN socio s ON i.id_socio = s.id_socio
INNER JOIN actividad a ON i.id_actividad = a.id_actividad
ORDER BY s.nombre ASC, a.nombre_actividad ASC;

-- Apartado 5.2: número de inscripciones de todas las actividades.
SELECT a.nombre_actividad, COUNT(i.id_inscripcion) AS socios_inscritos
FROM actividad a
LEFT JOIN inscripcion i ON a.id_actividad = i.id_actividad
GROUP BY a.id_actividad, a.nombre_actividad
ORDER BY socios_inscritos DESC, a.nombre_actividad ASC;

-- Apartado 5.3: actividades con una cuota superior a la media.
SELECT nombre_actividad, cuota_mensual
FROM actividad
WHERE cuota_mensual > (SELECT AVG(cuota_mensual) FROM actividad);
