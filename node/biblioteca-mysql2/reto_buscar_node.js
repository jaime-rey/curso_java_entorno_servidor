// Reto A (Día 23): buscar productos por nombre en Node.js. La conexión la lee db.js de .env
const readline = require("node:readline/promises");
const { createPool } = require("./db");

async function buscarPorNombre() {
    // Pedimos el texto por teclado
    const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
    const texto = await rl.question("Texto a buscar en el nombre: ");
    rl.close();

    const pool = createPool("tienda_objetos");
    try {
        // El hueco se rellena con el texto entre comodines %
        const [productos] = await pool.execute(
            "SELECT id_producto, nombre, precio, stock FROM producto WHERE nombre LIKE ?",
            ["%" + texto + "%"]);

        // La lista vacía tiene length 0
        if (productos.length === 0) {
            console.log("[!] No hay productos con «" + texto + "».");
        } else {
            for (const p of productos) {
                console.log("[#" + p.id_producto + "] " + p.nombre + " | " + p.precio + " € | Stock: " + p.stock);
            }
        }
    } catch (error) {
        console.log("[X] Error: " + error.message);
    } finally {
        await pool.end();
    }
}

buscarPorNombre().catch(function (error) {
    console.log("[X] No se pudo conectar: " + error.message);
});
