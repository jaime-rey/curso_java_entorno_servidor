async function listarLibros(pool) {
    const [filas] = await pool.execute(
        `SELECT id_libro, titulo, autor, disponible
         FROM libro
         ORDER BY titulo`
    );
    return filas;
}

async function buscarLibrosPorAutor(pool, autor) {
    const criterio = autor.trim();
    if (!criterio) {
        throw new TypeError('Escribe un nombre de autor para realizar la búsqueda.');
    }

    const [filas] = await pool.execute(
        `SELECT id_libro, titulo, autor, disponible
         FROM libro
         WHERE autor LIKE ?
         ORDER BY titulo`,
        [`%${criterio}%`]
    );
    return filas;
}

module.exports = { listarLibros, buscarLibrosPorAutor };
