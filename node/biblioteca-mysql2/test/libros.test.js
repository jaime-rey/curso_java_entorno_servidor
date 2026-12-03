const test = require('node:test');
const assert = require('node:assert/strict');
const { listarLibros, buscarLibrosPorAutor } = require('../lib/libros');

test('listarLibros consulta y devuelve las filas de la tabla libro', async () => {
    const librosEsperados = [{ id_libro: 3, titulo: 'Node.js para principiantes' }];
    const llamadas = [];
    const pool = {
        async execute(sql, parametros) {
            llamadas.push({ sql, parametros });
            return [librosEsperados];
        }
    };

    const resultado = await listarLibros(pool);

    assert.deepEqual(resultado, librosEsperados);
    assert.match(llamadas[0].sql, /FROM libro/);
    assert.match(llamadas[0].sql, /ORDER BY titulo/);
});

test('buscarLibrosPorAutor usa un parámetro para el criterio LIKE', async () => {
    const llamadas = [];
    const pool = {
        async execute(sql, parametros) {
            llamadas.push({ sql, parametros });
            return [[{ id_libro: 1, autor: 'Ana López' }]];
        }
    };

    const resultado = await buscarLibrosPorAutor(pool, ' Ana López ');

    assert.equal(resultado[0].autor, 'Ana López');
    assert.match(llamadas[0].sql, /autor LIKE \?/);
    assert.deepEqual(llamadas[0].parametros, ['%Ana López%']);
    assert.equal(llamadas[0].sql.includes('Ana López'), false);
});

test('buscarLibrosPorAutor rechaza un autor vacío sin consultar la base', async () => {
    let consultada = false;
    const pool = {
        async execute() {
            consultada = true;
            return [[]];
        }
    };

    await assert.rejects(
        buscarLibrosPorAutor(pool, '   '),
        { name: 'TypeError', message: 'Escribe un nombre de autor para realizar la búsqueda.' }
    );
    assert.equal(consultada, false);
});
