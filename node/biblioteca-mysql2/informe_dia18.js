const { createPool } = require('./db');

async function mostrarInforme(pool) {
    const [filas] = await pool.query(`
        SELECT categoria.nombre_categoria, COUNT(producto.id_producto) AS total_productos
        FROM categoria
        LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria
        GROUP BY categoria.id_categoria, categoria.nombre_categoria
        ORDER BY categoria.nombre_categoria
    `);

    console.log('=== PRODUCTOS POR CATEGORÍA (Node.js) ===');
    for (const fila of filas) {
        console.log(`${fila.nombre_categoria}: ${fila.total_productos}`);
    }
}

async function ejecutar() {
    const pool = createPool('tienda_estadisticas');
    try {
        await mostrarInforme(pool);
    } finally {
        await pool.end();
    }
}

if (require.main === module) {
    ejecutar().catch((error) => {
        console.error(`No se pudo consultar la tienda: ${error.message}`);
        process.exitCode = 1;
    });
}

module.exports = { mostrarInforme };
