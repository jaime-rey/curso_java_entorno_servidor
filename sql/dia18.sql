-- Script de partida del día 18.
-- ATENCIÓN: borra la base de datos tienda_estadisticas y todos sus datos.
DROP DATABASE IF EXISTS tienda_estadisticas;
CREATE DATABASE tienda_estadisticas;
USE tienda_estadisticas;

CREATE TABLE categoria (
    id_categoria INT PRIMARY KEY,
    nombre_categoria VARCHAR(50) NOT NULL
);

CREATE TABLE producto (
    id_producto INT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    precio DECIMAL(8,2) NOT NULL,
    stock INT NOT NULL,
    id_categoria INT NOT NULL,
    FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
);

-- Gaming se deja sin productos para practicar LEFT JOIN.
INSERT INTO categoria (id_categoria, nombre_categoria) VALUES
    (1, 'Informática'),
    (2, 'Audio'),
    (3, 'Accesorios'),
    (4, 'Gaming');

INSERT INTO producto (id_producto, nombre, precio, stock, id_categoria) VALUES
    (1, 'Portátil Pro 16GB', 850.00, 5, 1),
    (2, 'Monitor IPS 24', 149.99, 12, 1),
    (3, 'Tablet 10 pulgadas', 220.00, 8, 1),
    (4, 'Auriculares Bluetooth', 45.50, 25, 2),
    (5, 'Altavoz Portátil', 35.00, 18, 2),
    (6, 'Teclado USB Básico', 19.95, 40, 3),
    (7, 'Ratón Óptico USB', 12.50, 50, 3);

    -- CONSULTA 1: todos los productos, del más barato al más caro
SELECT nombre, precio
FROM producto
-- ASC = de menor a mayor (si no escribes nada, MySQL usa ASC)
ORDER BY precio ASC;
-- CONSULTA 2: el TOP 3 de los más caros
SELECT nombre, precio FROM producto ORDER BY precio DESC LIMIT 3;

-- Ejemplos del apartado 2: BETWEEN, IN, LIKE y AND.
SELECT nombre, precio
FROM producto
WHERE precio BETWEEN 20.00 AND 200.00;

SELECT nombre, id_categoria
FROM producto
WHERE id_categoria IN (2, 3);

SELECT nombre, precio
FROM producto
WHERE nombre LIKE '%USB%';

SELECT nombre, precio
FROM producto
WHERE id_categoria = 1 AND precio < 300.00;

-- Ejemplo del apartado 3: informe de toda la tienda.
SELECT COUNT(*) AS total_productos, SUM(stock) AS unidades_almacen,
       ROUND(AVG(precio), 2) AS precio_medio, MAX(precio) AS mas_caro,
       MIN(precio) AS mas_barato
FROM producto;

-- Ejemplos del apartado 4: GROUP BY y HAVING.
SELECT id_categoria, COUNT(*) AS cantidad_articulos,
       SUM(stock) AS stock_categoria, ROUND(AVG(precio), 2) AS media_precio
FROM producto
GROUP BY id_categoria;

SELECT id_categoria, COUNT(*) AS cantidad_articulos
FROM producto
GROUP BY id_categoria
HAVING COUNT(*) > 2;

-- Ejemplo del apartado 5: COUNT de productos en todas las categorías.
SELECT categoria.nombre_categoria, COUNT(producto.id_producto) AS total_productos
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY total_productos DESC, categoria.nombre_categoria;

-- Ejemplo para comparar: COUNT(*) cuenta una fila para Gaming aunque esté vacía.
SELECT categoria.nombre_categoria, COUNT(*) AS total_productos
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY total_productos DESC, categoria.nombre_categoria;

-- Ejemplos del apartado 6: NULL, COALESCE e IS NULL.
SELECT categoria.nombre_categoria, MAX(producto.precio) AS mas_caro
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria;

SELECT categoria.nombre_categoria, COALESCE(MAX(producto.precio), 0) AS mas_caro
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria;

SELECT categoria.nombre_categoria
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
WHERE producto.id_producto IS NULL;

-- Consultas de los ejemplos Java de los apartados 7.1 y 7.2.
SELECT COUNT(*) AS total, SUM(stock) AS unidades,
       AVG(precio) AS media, MAX(precio) AS maximo
FROM producto;

SELECT categoria.nombre_categoria AS categoria,
       COUNT(producto.id_producto) AS productos,
       ROUND(AVG(producto.precio), 2) AS media
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY productos DESC, categoria.nombre_categoria;

-- Ejemplo de Node.js del apartado 8: equivale al LEFT JOIN del apartado 5.
-- La variante ordenada alfabéticamente corresponde a la práctica 10.
SELECT categoria.nombre_categoria, COUNT(producto.id_producto) AS total_productos
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY categoria.nombre_categoria;

-- Práctica 1: los tres productos con menos stock.
SELECT nombre, stock
FROM producto
ORDER BY stock ASC
LIMIT 3;

-- Práctica 2a: productos cuyo nombre empieza por T.
SELECT nombre, precio
FROM producto
WHERE nombre LIKE 'T%';

-- Práctica 2b: productos con entre 10 y 30 unidades.
SELECT nombre, stock
FROM producto
WHERE stock BETWEEN 10 AND 30;

-- Práctica 3: informe de Accesorios.
SELECT COUNT(*) AS productos, SUM(stock) AS unidades,
       ROUND(AVG(precio), 2) AS precio_medio
FROM producto
WHERE id_categoria = 3;

-- Práctica 4: precios máximo y mínimo de cada categoría con productos.
SELECT id_categoria, MAX(precio) AS mas_caro, MIN(precio) AS mas_barato
FROM producto
GROUP BY id_categoria;

-- Práctica 5: categorías con más de 50 unidades.
SELECT id_categoria, SUM(stock) AS unidades
FROM producto
GROUP BY id_categoria
HAVING SUM(stock) > 50;

-- Práctica 6: unidades de todas las categorías, incluidas las vacías.
SELECT categoria.nombre_categoria, COALESCE(SUM(producto.stock), 0) AS unidades
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY unidades DESC;

-- Práctica 7: precio mínimo de todas las categorías.
SELECT categoria.nombre_categoria, COALESCE(MIN(producto.precio), 0) AS mas_barato
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY categoria.nombre_categoria;

-- Prácticas 8 y 9: InformeCategoria.java y TopCaros.java.
-- Usan db.properties del proyecto biblioteca-jdbc y la base tienda_estadisticas.
-- En Java la práctica 8 usa WHERE id_categoria = ?; aquí se prueba con 1.
SELECT COUNT(*) AS productos, AVG(precio) AS media
FROM producto
WHERE id_categoria = 1;

-- Práctica 10: node/biblioteca-mysql2/informe_dia18.js.

-- Ejercicio 1: los dos productos más baratos de Informática.
SELECT nombre, precio
FROM producto
WHERE id_categoria = 1
ORDER BY precio ASC
LIMIT 2;

-- Ejercicio 2: % permite que USB o Portátil aparezcan en cualquier posición.
SELECT nombre, precio
FROM producto
WHERE nombre LIKE '%USB%' OR nombre LIKE '%Portátil%'
ORDER BY precio ASC;

-- Ejercicio 3: productos de Audio o Accesorios entre 15 y 50 euros.
SELECT nombre, precio, id_categoria
FROM producto
WHERE id_categoria IN (2, 3) AND precio BETWEEN 15 AND 50
ORDER BY precio ASC;

-- Ejercicio 4: informe de Informática.
SELECT COUNT(*) AS productos, SUM(stock) AS unidades,
       ROUND(AVG(precio), 2) AS precio_medio,
       ROUND(SUM(precio * stock), 2) AS valor_almacen
FROM producto
WHERE id_categoria = 1;

-- Ejercicio 5: informe de cada categoría con productos.
SELECT categoria.nombre_categoria, COUNT(*) AS productos,
       SUM(producto.stock) AS unidades,
       ROUND(AVG(producto.precio), 2) AS precio_medio,
       ROUND(SUM(producto.precio * producto.stock), 2) AS valor_almacen
FROM categoria
INNER JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY valor_almacen DESC;

-- Ejercicio 6: categorías cuyo precio medio supera los 30 euros.
SELECT categoria.nombre_categoria, ROUND(AVG(producto.precio), 2) AS precio_medio
FROM categoria
INNER JOIN producto ON categoria.id_categoria = producto.id_categoria
GROUP BY categoria.id_categoria, categoria.nombre_categoria
HAVING AVG(producto.precio) > 30;

-- Retos A y B: BuscadorProductos.java y ResumenCategoriasJDBC.java.

-- Reto C: todas las categorías, contando solo productos de más de 30 euros.
SELECT categoria.nombre_categoria, COUNT(producto.id_producto) AS productos
FROM categoria
LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
    AND producto.precio > 30
GROUP BY categoria.id_categoria, categoria.nombre_categoria
ORDER BY categoria.nombre_categoria;