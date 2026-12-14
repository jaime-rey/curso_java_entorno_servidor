// Práctica 6 (Día 23): la tienda con mysql2. La conexión la lee db.js de .env
const { createPool } = require("./db");

// async: esta función tiene esperas (await) dentro
async function main() {
    // PASO 1 (CONECTAR): un pool de conexiones a la base de datos tienda_objetos
    const pool = createPool("tienda_objetos");

    try {
        // 1) SELECT: mysql2 ya devuelve una lista de OBJETOS (como nuestro ArrayList<Producto>)
        const [productos] = await pool.execute(
            "SELECT id_producto, nombre, precio, stock FROM producto");
        console.log("=== CATÁLOGO (" + productos.length + " productos) ===");

        // Cada elemento es un objeto: se lee con punto y el nombre de la columna
        for (const p of productos) {
            console.log("[#" + p.id_producto + "] " + p.nombre + " | " + p.precio + " €");
        }

        // 2) INSERT: el número nuevo llega en resultado.insertId (como getGeneratedKeys() en Java)
        const [resultado] = await pool.execute(
            "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)",
            ["Alfombrilla Gaming XL", 18.50, 25]);
        console.log("[OK] Producto insertado con el número " + resultado.insertId + ".");
    } catch (error) {
        console.log("[X] Error: " + error.message);
    } finally {
        // Se ejecuta siempre: cerramos el pool
        await pool.end();
    }
}

// Llamamos a la función. .catch() recoge el error si ni siquiera se pudo conectar
main().catch(function (error) {
    console.log("[X] No se pudo conectar: " + error.message);
});
