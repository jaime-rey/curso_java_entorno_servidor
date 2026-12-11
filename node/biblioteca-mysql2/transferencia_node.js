// Usamos db.js: lee la conexión de .env (DB_USER, DB_PASSWORD, DB_PORT...), no del código
const { createPool } = require("./db");

// Los datos de la transferencia
const ID_ORIGEN = 1;
const ID_DESTINO = 2;
const IMPORTE = 100;

// async: esta función tiene esperas (await) dentro
async function transferir() {
    // Base de datos del banco (banco_jdbc). Es un grupo de conexiones: pedimos una
    const pool = createPool("banco_jdbc");

    // PASO 1 (CONECTAR): await = espera a que MySQL conteste antes de seguir
    const conexion = await pool.getConnection();

    try {
        // EMPIEZA LA TRANSACCIÓN: igual que con.setAutoCommit(false) en Java
        await conexion.beginTransaction();

        // PASO 1 de la transferencia. execute() devuelve una lista: [resultado, ...]
        // Con [resta] nos quedamos solo con lo primero
        const [resta] = await conexion.execute(
            "UPDATE cuenta SET saldo = saldo - ? WHERE id_cuenta = ?", [IMPORTE, ID_ORIGEN]);

        // PASO 2 de la transferencia
        const [suma] = await conexion.execute(
            "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?", [IMPORTE, ID_DESTINO]);

        // affectedRows es el «filas» de Java: 0 si la cuenta no existe
        if (resta.affectedRows !== 1 || suma.affectedRows !== 1) {
            // throw lanza un error a propósito: saltamos directamente al catch
            throw new Error("alguna cuenta no existe");
        }

        // TODO BIEN: guardamos los dos cambios a la vez
        await conexion.commit();
        console.log("[OK] Transferencia de " + IMPORTE + " € confirmada con COMMIT.");
    } catch (error) {
        // ALGO HA FALLADO: deshacemos todo
        await conexion.rollback();
        console.log("[X] Se ha hecho ROLLBACK: " + error.message);
    } finally {
        // finally se ejecuta SIEMPRE: devolvemos la conexión al pool y cerramos el pool
        conexion.release();
        await pool.end();
    }
}

// Llamamos a la función para que empiece todo
// .catch() recoge el error si ni siquiera se pudo conectar (por ejemplo, contraseña mal)
transferir().catch(function (error) {
    console.log("[X] No se pudo conectar: " + error.message);
});
