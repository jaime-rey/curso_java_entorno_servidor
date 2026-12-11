// Ejercicio 5 en Node.js: no transfiere si el saldo de la cuenta 1 no alcanza
const readline = require("node:readline/promises");
const { createPool } = require("./db");

// La cuenta origen y la destino son fijas: Ana (1) paga a Carlos (2)
const ID_ORIGEN = 1;
const ID_DESTINO = 2;

async function transferirConSaldo() {
    // Pedimos el importe por teclado (aceptamos coma o punto)
    const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
    const respuesta = await rl.question("Importe a transferir (€): ");
    rl.close();
    const importe = Number(respuesta.replace(",", "."));

    const pool = createPool("banco_jdbc");
    const conexion = await pool.getConnection();

    try {
        // 1. EMPEZAR
        await conexion.beginTransaction();

        // 2. COMPROBAR EL SALDO antes de tocar nada.
        // execute() devuelve [filas]; el DECIMAL llega como texto, por eso Number()
        const [filas] = await conexion.execute(
            "SELECT saldo FROM cuenta WHERE id_cuenta = ?", [ID_ORIGEN]);
        if (filas.length === 0) {
            throw new Error("la cuenta " + ID_ORIGEN + " no existe");
        }
        const saldo = Number(filas[0].saldo);

        if (saldo < importe) {
            // Sin saldo no hay transferencia: DESHACEMOS
            await conexion.rollback();
            console.log("[!] Saldo insuficiente: hay " + saldo.toFixed(2) + " € y quieres transferir "
                + importe.toFixed(2) + " €.");
        } else {
            // 3. LOS PASOS
            const [resta] = await conexion.execute(
                "UPDATE cuenta SET saldo = saldo - ? WHERE id_cuenta = ?", [importe, ID_ORIGEN]);
            const [suma] = await conexion.execute(
                "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?", [importe, ID_DESTINO]);
            if (resta.affectedRows !== 1 || suma.affectedRows !== 1) {
                throw new Error("alguna cuenta no existe");
            }

            // 4. GUARDAR
            await conexion.commit();
            console.log("[OK] Transferencia de " + importe.toFixed(2) + " € hecha y guardada con COMMIT.");
        }
    } catch (error) {
        // ALGO HA FALLADO: no se guarda nada
        await conexion.rollback();
        console.log("[X] Se ha hecho ROLLBACK: " + error.message);
    } finally {
        conexion.release();
        await pool.end();
    }
}

transferirConSaldo().catch(function (error) {
    console.log("[X] No se pudo conectar: " + error.message);
});
