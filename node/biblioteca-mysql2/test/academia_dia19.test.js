const test = require('node:test');
const assert = require('node:assert/strict');
const { ejecutar, mostrarAprobados, mostrarSuspensos } = require('../academia_dia19');

test('aprobados consulta las matrículas con sus alumnos y cursos', async () => {
    let consulta;
    const salida = [];
    const pool = {
        async execute(sql) {
            consulta = sql;
            return [[{ nombre: 'Ana', titulo: 'Java', nota_final: '5.00' }]];
        }
    };
    await mostrarAprobados(pool, (linea) => salida.push(linea));
    assert.match(consulta, /JOIN alumno ON matricula\.id_alumno = alumno\.id_alumno/);
    assert.match(consulta, /JOIN curso ON matricula\.id_curso = curso\.id_curso/);
    assert.match(consulta, /matricula\.nota_final >= 5/);
    assert.match(consulta, /ORDER BY matricula\.nota_final DESC/);
    assert.deepEqual(salida, ['=== MATRÍCULAS APROBADAS (Node.js) ===', 'Ana | Java | 5.00']);
});

test('consulta parametrizada para límites 5, 7 y 4, incluidos resultados vacíos', async () => {
    const pool = {
        async execute(sql, valores) {
            assert.match(sql, /matricula\.nota_final < \?/);
            assert.match(sql, /ORDER BY matricula\.nota_final DESC/);
            assert.equal(valores.length, 1);
            assert.equal(typeof valores[0], 'number');
            const filas = [
                { nombre: 'Carlos Ruiz', titulo: 'Java desde Cero', nota_final: '6.00' },
                { nombre: 'Elena Gómez', titulo: 'Bases de Datos MySQL', nota_final: '4.50' }
            ];
            return [filas.filter((fila) => Number(fila.nota_final) < valores[0])];
        }
    };
    for (const [limite, esperado] of [
        ['5', [
            '=== MATRÍCULAS CON NOTA MENOR QUE 5 (Node.js) ===',
            'Elena Gómez | Bases de Datos MySQL | 4.50', 'Total: 1 matrícula(s)'
        ]],
        ['7', [
            '=== MATRÍCULAS CON NOTA MENOR QUE 7 (Node.js) ===',
            'Carlos Ruiz | Java desde Cero | 6.00',
            'Elena Gómez | Bases de Datos MySQL | 4.50', 'Total: 2 matrícula(s)'
        ]],
        ['4', [
            '=== MATRÍCULAS CON NOTA MENOR QUE 4 (Node.js) ===',
            '[OK] Nadie tiene una nota menor que 4.', 'Total: 0 matrícula(s)'
        ]]
    ]) {
        const salida = [];
        await mostrarSuspensos(pool, limite, (linea) => salida.push(linea));
        assert.deepEqual(salida, esperado);
    }
});

test('acepta los extremos y límites decimales como parámetros numéricos', async () => {
    for (const limite of ['0', '10', '4.5']) {
        const pool = {
            async execute(sql, valores) {
                assert.deepEqual(valores, [Number(limite)]);
                return [[]];
            }
        };
        await mostrarSuspensos(pool, limite, () => {});
    }
});

test('valida argumentos antes de crear el pool', async () => {
    const crearPool = () => { throw new Error('No debe crear un pool'); };
    for (const args of [
        [], ['otro'], ['aprobados', '5'], ['suspensos', ''],
        ['suspensos', ' '], ['suspensos', '-1'], ['suspensos', '10.1'],
        ['suspensos', '5 OR 1=1'], ['suspensos', 'NaN'], ['suspensos', '5', 'extra']
    ]) {
        await assert.rejects(ejecutar(args, crearPool), /Uso:|El límite debe ser/);
    }
});

test('ejecutar usa academia_pro, límite 5 por defecto y cierra el pool', async () => {
    let base;
    let parametros;
    let cerrado = false;
    const pool = {
        async execute(sql, valores) { parametros = valores; return [[]]; },
        async end() { cerrado = true; }
    };
    await ejecutar(['suspensos'], (nombre) => { base = nombre; return pool; }, () => {});
    assert.equal(base, 'academia_pro');
    assert.deepEqual(parametros, [5]);
    assert.equal(cerrado, true);
});

test('cierra el pool y propaga errores de consulta', async () => {
    let cerrado = false;
    const error = new Error('consulta fallida');
    const pool = {
        async execute() { throw error; },
        async end() { cerrado = true; }
    };
    await assert.rejects(ejecutar(['aprobados'], () => pool), error);
    assert.equal(cerrado, true);
});
