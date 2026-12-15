-- Reto opcional: ejecutar una sola vez sobre academia_pro.
-- Crea tablas permanentes; no elimina ni modifica las existentes.
USE academia_pro;

CREATE TABLE profesor (
    id_profesor INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    dni VARCHAR(9) NOT NULL UNIQUE,
    activo BOOLEAN DEFAULT TRUE
);

CREATE TABLE imparte (
    id_profesor INT NOT NULL,
    id_curso INT NOT NULL,
    horas_semana INT DEFAULT 4,
    UNIQUE (id_profesor, id_curso),
    FOREIGN KEY (id_profesor) REFERENCES profesor(id_profesor),
    FOREIGN KEY (id_curso) REFERENCES curso(id_curso)
);

INSERT INTO profesor (nombre, dni) VALUES
    ('Marta Sanz', '12345678A'),
    ('Jorge Díaz', '87654321B');
INSERT INTO imparte (id_profesor, id_curso)
SELECT p.id_profesor, c.id_curso
FROM profesor p CROSS JOIN curso c
WHERE p.dni = '12345678A'
  AND c.titulo IN ('Java desde Cero', 'Bases de Datos MySQL');

INSERT INTO imparte (id_profesor, id_curso, horas_semana)
SELECT p.id_profesor, c.id_curso, 6
FROM profesor p CROSS JOIN curso c
WHERE p.dni = '87654321B' AND c.titulo = 'Node.js y Servidores HTTP';

SELECT p.nombre, p.dni, c.titulo, i.horas_semana
FROM imparte i
JOIN profesor p ON p.id_profesor = i.id_profesor
JOIN curso c ON c.id_curso = i.id_curso;

-- Debe fallar por DNI duplicado; ejecutar por separado para comprobar UNIQUE:
-- INSERT INTO profesor (nombre, dni) VALUES ('Otro profesor', '12345678A');
