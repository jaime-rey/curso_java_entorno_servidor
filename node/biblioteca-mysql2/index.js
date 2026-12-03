const { createPool } = require('./db');
const { listarLibros, buscarLibrosPorAutor } = require('./lib/libros');

function mostrarAyuda() {
    console.log('Uso:');
    console.log('  npm start                         Lista todos los libros');
    console.log('  npm run buscar -- "Ana López"    Busca libros por autor');
}

function mostrarLibros(libros) {
    if (libros.length === 0) {
        console.log('No se encontraron libros.');
        return;
    }

    console.table(libros.map((libro) => ({
        id: libro.id_libro,
        título: libro.titulo,
        autor: libro.autor,
        disponible: libro.disponible ? 'Sí' : 'No'
    })));
}

async function ejecutar() {
    const [accion = 'listar', ...argumentos] = process.argv.slice(2);
    if (accion !== 'listar' && accion !== 'buscar') {
        mostrarAyuda();
        process.exitCode = 1;
        return;
    }

    if (accion === 'buscar' && !argumentos.join(' ').trim()) {
        mostrarAyuda();
        process.exitCode = 1;
        return;
    }

    const pool = createPool();
    try {
        const libros = accion === 'buscar'
            ? await buscarLibrosPorAutor(pool, argumentos.join(' '))
            : await listarLibros(pool);
        mostrarLibros(libros);
    } finally {
        await pool.end();
    }
}

ejecutar().catch((error) => {
    console.error(`No se pudo consultar la biblioteca: ${error.message}`);
    process.exitCode = 1;
});
