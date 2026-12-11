// El paquete (la carpeta) donde está esta clase
package com.cursojava;

// La conexión: con ella controlamos commit() y rollback()
import java.sql.Connection;
// Las dos sentencias UPDATE con huecos ?
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;

public class TransferenciaSegura {

    public static void main(String[] args) {
        // Los datos de la transferencia
        // Cuenta de Ana: de aquí SALE el dinero
        int idOrigen = 2;
        // Cuenta de Carlos: aquí LLEGA el dinero
        int idDestino = 1;
        // Cuántos euros
        double importe = 25.50;

        // Paso 1 de la transferencia: quitar el dinero a la cuenta origen
        String sqlRestar =
                "UPDATE cuenta SET saldo = saldo - ? WHERE id_cuenta = ?";
        // Paso 2 de la transferencia: sumar el dinero a la cuenta destino
        String sqlSumar =
                "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?";

        // Los tres recursos en el try, como siempre: Java los cierra solos al
        // final
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement psRestar = con.prepareStatement(sqlRestar);
                PreparedStatement psSumar = con.prepareStatement(sqlSumar)) {

            // 1. EMPEZAR: apagamos el guardado automático
            // Desde aquí, los cambios quedan «a lápiz» hasta el commit()
            con.setAutoCommit(false);

            // 2. LOS PASOS
            // Paso 1: restamos el importe a la cuenta origen
            psRestar.setDouble(1, importe);
            psRestar.setInt(2, idOrigen);
            // executeUpdate() dice cuántas filas ha cambiado (0 si la cuenta no
            // existe)
            int filasOrigen = psRestar.executeUpdate();

            // Paso 2: sumamos el importe a la cuenta destino
            psSumar.setDouble(1, importe);
            psSumar.setInt(2, idDestino);
            int filasDestino = psSumar.executeUpdate();

            // 3. DECIDIR: ¿existían las DOS cuentas? Entonces cada UPDATE cambió
            // 1 fila
            if (filasOrigen == 1 && filasDestino == 1) {
                // Todo bien: GUARDAMOS los dos cambios a la vez
                con.commit();
                System.out.println("[OK] Transferencia hecha y guardada con COMMIT.");
            } else {
                // Alguna cuenta no existe: DESHACEMOS lo que se hubiera hecho
                con.rollback();
                System.out.println("[!] Alguna cuenta no existe. ROLLBACK: no ha cambiado nada.");
            }
        } catch (SQLException e) {
            // 4. SI HAY UN ERROR: no se llegó al commit(), así que no se guarda nada
            System.out.println("[X] Error: no se ha guardado nada. " + e.getMessage());
        }
    }
}
