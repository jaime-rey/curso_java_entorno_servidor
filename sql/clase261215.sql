CREATE DATABASE gimnasio;

USE gimnasio;

CREATE TABLE monitor (
    codMonitor INT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL
);

CREATE TABLE sala(
    numSala INT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL,
    aforo INT NOT NULL,
    CONSTRAINT chk_aforo CHECK (aforo>0)
);


CREATE TABLE actividad (
    codActividad INT PRIMARY KEY,
    nombre VARCHAR(40) NOT NULL,
    nivel VARCHAR(40) NOT NULL,
    responsable INT NOT NULL,
    CONSTRAINT chk_nivel CHECK(nivel IN ('inicial','medio','avanzado')),
    FOREIGN KEY (responsable) REFERENCES monitor(codMonitor)
);

INSERT INTO monitor VALUES (1, 'Joaquín'), (2, 'Ana');

INSERT INTO sala VALUES (1, 'Sala azul', 20), (2, 'Salaverde',30);

SELECT * FROM sala;

INSERT INTO actividad VALUES
    (1, 'Spinning',        'inicial',  1),
    (2, 'Yoga',            'inicial',  2),
    (3, 'Pilates',         'medio',    2),
    (4, 'Body Pump',       'medio',    1),
    (5, 'CrossFit',        'avanzado', 1),
    (6, 'Zumba',           'inicial',  2),
    (7, 'Boxeo',           'avanzado', 1),
    (8, 'Entrenamiento funcional', 'medio', 2);

SELECT * FROM actividad;

CREATE TABLE socio (
  dni VARCHAR(9) PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL,
  cuota VARCHAR(10) NOT NULL,
  recomendadoPor VARCHAR(9) NULL,
  CONSTRAINT chk_cuota
    CHECK (cuota IN ('Básica', 'Premium')),
  FOREIGN KEY (recomendadoPor) REFERENCES socio(dni)
);



INSERT INTO socio VALUES
    ('11111111A', 'Lucía Martín',    'Premium', NULL),
    ('22222222B', 'Carlos Ruiz',     'Básica',  NULL),
    ('33333333C', 'Marta Gómez',     'Premium', '11111111A'),
    ('44444444D', 'Pablo Sánchez',   'Básica',  '11111111A'),
    ('55555555E', 'Elena Torres',    'Básica',  '22222222B'),
    ('66666666F', 'Javier López',    'Premium', '33333333C'),
    ('77777777G', 'Sara Navarro',    'Básica',  NULL),
    ('88888888H', 'Andrés Moreno',   'Premium', '66666666F');

SELECT * FROM socio;