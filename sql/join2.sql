USE biblioteca;

-- Queremos ver cada préstamo con el NOMBRE del socio, no con su número
-- 1) Qué columnas queremos ver. Se escribe tabla.columna para saber de qué tabla
-- sale cada una
SELECT usuario.nombre, prestamo.fecha_prestamo
    -- 2) La tabla de la que partimos: prestamo
FROM prestamo
    -- 3) La tabla que añadimos (usuario) y el PUENTE entre las dos (ON):
    -- junta cada préstamo con el socio que tiene el mismo id_usuario
    INNER JOIN usuario ON prestamo.id_usuario = usuario.id_usuario;

SELECT usuario.nombre, prestamo.fecha_prestamo
FROM prestamo
    INNER JOIN usuario ON prestamo.id_usuario = usuario.id_usuario;

SELECT l.titulo as libro, u.nombre as usuario, p.fecha_prestamo as fecha
FROM
    prestamo p
    INNER JOIN libro l ON p.id_libro = l.id_libro
    INNER JOIN usuario u ON p.id_usuario = u.id_usuario
where
    u.nombre = 'Laura Gómez'
order by p.fecha_prestamo DESC;

SELECT u.nombre as usuario, u.email as email, l.titulo as fecha
FROM
    prestamo p
    INNER JOIN libro l ON p.id_libro = l.id_libro
    INNER JOIN usuario u ON p.id_usuario = u.id_usuario
order by l.titulo;