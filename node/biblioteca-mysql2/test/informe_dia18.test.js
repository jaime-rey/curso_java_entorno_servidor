const test = require('node:test');
const assert = require('node:assert/strict');
const { mostrarInforme } = require('../informe_dia18');

test('muestra las categorías recibidas, incluida la vacía, en orden alfabético', async () => {
    let consulta;
    const pool = {
        async query(sql) {
            consulta = sql;
            return [[
                { nombre_categoria: 'Accesorios', total_productos: 2 },
                { nombre_categoria: 'Gaming', total_productos: 0 }
            ]];
        }
    };
    const salida = [];
    const logOriginal = console.log;
    console.log = (linea) => salida.push(linea);
    try {
        await mostrarInforme(pool);
    } finally {
        console.log = logOriginal;
    }

    assert.match(consulta, /LEFT JOIN producto/);
    assert.match(consulta, /COUNT\(producto\.id_producto\)/);
    assert.match(consulta, /ORDER BY categoria\.nombre_categoria/);
    assert.deepEqual(salida, [
        '=== PRODUCTOS POR CATEGORÍA (Node.js) ===',
        'Accesorios: 2',
        'Gaming: 0'
    ]);
});
