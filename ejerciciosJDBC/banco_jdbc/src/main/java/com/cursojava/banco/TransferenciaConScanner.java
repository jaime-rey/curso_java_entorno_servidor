// El paquete (la carpeta) donde está esta clase
package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

// La conexión: con ella controlamos commit() y rollback()
import java.sql.Connection;
// Las dos sentencias UPDATE con huecos ?
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class TransferenciaConScanner {

    public static void main() {
        // Los datos de la transferencia los escribe el usuario
        int idOrigen;
        int idDestino;
        double importe;

        // El Scanner solo se necesita para leer los datos: se cierra al terminar
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Cuenta origen (de donde sale el dinero): ");
            idOrigen = teclado.nextInt();
            System.out.print("Cuenta destino (donde llega el dinero): ");
            idDestino = teclado.nextInt();
            System.out.print("Importe (€): ");
            importe = teclado.nextDouble();
        }

        // Paso 1 de la transferencia: quitar el dinero a la cuenta origen
        String sqlRestar = "UPDATE cuenta SET saldo = saldo - ? WHERE id_cuenta = ?";
        // Paso 2 de la transferencia: sumar el dinero a la cuenta destino
        String sqlSumar = "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement psRestar = con.prepareStatement(sqlRestar);
                PreparedStatement psSumar = con.prepareStatement(sqlSumar)) {

            // 1. EMPEZAR: desde aquí, los cambios quedan «a lápiz»
            con.setAutoCommit(false);

            // 2. LOS PASOS
            psRestar.setDouble(1, importe);
            psRestar.setInt(2, idOrigen);
            int filasOrigen = psRestar.executeUpdate();

            psSumar.setDouble(1, importe);
            psSumar.setInt(2, idDestino);
            int filasDestino = psSumar.executeUpdate();

            // 3. DECIDIR: ¿existían las DOS cuentas?
            if (filasOrigen == 1 && filasDestino == 1) {
                con.commit();
                System.out.println("[OK] Transferencia hecha y guardada con COMMIT.");
            } else {
                con.rollback();
                System.out.println("[!] Alguna cuenta no existe. ROLLBACK: no ha cambiado nada.");
            }
        } catch (SQLException e) {
            // 4. SI HAY UN ERROR: no se llegó al commit(), así que no se guarda nada
            System.out.println("[X] Error: no se ha guardado nada. " + e.getMessage());
        }
    }
}
