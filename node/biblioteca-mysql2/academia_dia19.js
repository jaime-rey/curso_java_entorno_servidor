const { createPool } = require('./db');

function validarLimite(valor) {
    if (typeof valor !== 'string' || !/^(?:\d+)(?:\.\d+)?$/.test(valor)) {
        throw new TypeError('El límite debe ser una nota entre 0 y 10.');
    }
    const limite = Number(valor);
    if (!Number.isFinite(limite) || limite < 0 || limite > 10) {
        throw new TypeError('El límite debe ser una nota entre 0 y 10.');
    }
    return limite;
}

async function mostrarAprobados(pool, log = console.log) {
    const [filas] = await pool.execute(`
        SELECT alumno.nombre, curso.titulo, matricula.nota_final
        FROM matricula
        JOIN alumno ON matricula.id_alumno = alumno.id_alumno
        JOIN curso ON matricula.id_curso = curso.id_curso
        WHERE matricula.nota_final >= 5
        ORDER BY matricula.nota_final DESC
    `);
    log('=== MATRÍCULAS APROBADAS (Node.js) ===');
    for (const fila of filas) {
        log(`${fila.nombre} | ${fila.titulo} | ${fila.nota_final}`);
    }
    if (filas.length === 0) log('No hay aprobados.');
}

async function mostrarSuspensos(pool, limite, log = console.log) {
    const notaLimite = validarLimite(limite);
    const [filas] = await pool.execute(`
        SELECT alumno.nombre, curso.titulo, matricula.nota_final
        FROM matricula
        JOIN alumno ON matricula.id_alumno = alumno.id_alumno
        JOIN curso ON matricula.id_curso = curso.id_curso
        WHERE matricula.nota_final < ?
        ORDER BY matricula.nota_final DESC
    `, [notaLimite]);
    log(`=== MATRÍCULAS CON NOTA MENOR QUE ${notaLimite} (Node.js) ===`);
    for (const fila of filas) {
        log(`${fila.nombre} | ${fila.titulo} | ${fila.nota_final}`);
    }
    if (filas.length === 0) log(`[OK] Nadie tiene una nota menor que ${notaLimite}.`);
    log(`Total: ${filas.length} matrícula(s)`);
}

async function ejecutar(args, crearPool = createPool, log = console.log) {
    const [accion, limite = '5'] = args;
    if ((accion !== 'aprobados' && accion !== 'suspensos') ||
        args.length > (accion === 'suspensos' ? 2 : 1)) {
        throw new Error('Uso: node academia_dia19.js aprobados | suspensos [límite]');
    }
    if (accion === 'suspensos') validarLimite(limite);

    const pool = crearPool('academia_pro');
    try {
        if (accion === 'aprobados') {
            await mostrarAprobados(pool, log);
        } else {
            await mostrarSuspensos(pool, limite, log);
        }
    } finally {
        await pool.end();
    }
}

if (require.main === module) {
    ejecutar(process.argv.slice(2)).catch((error) => {
        console.error(`No se pudo consultar la academia: ${error.message}`);
        process.exitCode = 1;
    });
}

module.exports = { ejecutar, mostrarAprobados, mostrarSuspensos };
