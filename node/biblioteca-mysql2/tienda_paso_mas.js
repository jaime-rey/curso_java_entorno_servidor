// Práctica 6 · Un paso más (Día 23): la tienda con mysql2. La conexión la lee db.js de .env
const { createPool } = require("./db");

// async: esta función tiene esperas (await) dentro
async function main() {
    // PASO 1 (CONECTAR)
    const pool = createPool("tienda_objetos");

    try {
        // a) Un SELECT con ? : los productos de menos de 20 unidades
        const [pocos] = await pool.execute(
            "SELECT id_producto, nombre, stock FROM producto WHERE stock < ?", [20]);
        console.log("=== MENOS DE 20 UNIDADES ===");

        // Cada fila ya es un objeto: p.nombre, p.stock...
        for (const p of pocos) {
            console.log("[#" + p.id_producto + "] " + p.nombre + " | Stock: " + p.stock);
        }
        // .length es el size() de JavaScript
        console.log("Productos con poco stock: " + pocos.length);

        // b) El valor del almacén, sumado en JavaScript
        const [productos] = await pool.execute("SELECT precio, stock FROM producto");
        let valor = 0;
        for (const p of productos) {
            // ¡Ojo! El DECIMAL llega como texto ("59.95"): Number() lo convierte en número
            valor = valor + Number(p.precio) * p.stock;
        }
        // toFixed(2) deja 2 decimales (como String.format("%.2f") en Java)
        console.log("Valor del almacén: " + valor.toFixed(2) + " €");

        // c) Insertamos un producto y lo volvemos a leer con su insertId
        const [resultado] = await pool.execute(
            "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)",
            ["Hub USB-C 7 puertos", 34.90, 18]);
        const [filas] = await pool.execute(
            "SELECT id_producto, nombre, precio, stock FROM producto WHERE id_producto = ?",
            [resultado.insertId]);

        // filas[0] es el primer (y único) objeto de la lista
        console.log("[OK] Nuevo: [#" + filas[0].id_producto + "] " + filas[0].nombre
            + " | " + filas[0].precio + " €");
    } catch (error) {
        console.log("[X] Error: " + error.message);
    } finally {
        // Se ejecuta siempre: cerramos el pool
        await pool.end();
    }
}

main().catch(function (error) {
    console.log("[X] No se pudo conectar: " + error.message);
});
