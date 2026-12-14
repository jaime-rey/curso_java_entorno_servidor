// El paquete (la carpeta) donde está esta clase
package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

// La conexión: con ella controlamos commit() y rollback()
import java.sql.Connection;
// Las sentencias con huecos ?
import java.sql.PreparedStatement;
// Las filas que nos devuelve un SELECT
import java.sql.ResultSet;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class TransferenciaConValidacionSaldo {

    public static void main() {
        // La cuenta origen y la destino son fijas: Ana (1) paga a Carlos (2)
        int idOrigen = 1;
        int idDestino = 2;

        String sqlSaldo = "SELECT saldo FROM cuenta WHERE id_cuenta = ?";
        String sqlRestar = "UPDATE cuenta SET saldo = saldo - ? WHERE id_cuenta = ?";
        String sqlSumar = "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?";

        // Pedimos el importe antes de abrir la conexión
        double importe;
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Importe a transferir (€): ");
            importe = teclado.nextDouble();
        }

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement psSaldo = con.prepareStatement(sqlSaldo);
                PreparedStatement psRestar = con.prepareStatement(sqlRestar);
                PreparedStatement psSumar = con.prepareStatement(sqlSumar)) {

            // 1. EMPEZAR
            con.setAutoCommit(false);

            // 2. COMPROBAR EL SALDO antes de tocar nada
            psSaldo.setInt(1, idOrigen);
            double saldo;
            try (ResultSet rs = psSaldo.executeQuery()) {
                if (!rs.next()) {
                    con.rollback();
                    System.out.println("[!] No existe la cuenta " + idOrigen + ". ROLLBACK: no ha cambiado nada.");
                    return;
                }
                saldo = rs.getDouble("saldo");
            }

            if (saldo < importe) {
                // Sin saldo no hay transferencia: DESHACEMOS (aquí no se ha cambiado nada
                // todavía)
                con.rollback();
                System.out.println("[!] Saldo insuficiente: hay " + String.format("%.2f", saldo)
                        + " € y quieres transferir " + String.format("%.2f", importe) + " €.");
            } else {
                // 3. LOS PASOS
                psRestar.setDouble(1, importe);
                psRestar.setInt(2, idOrigen);
                psRestar.executeUpdate();

                psSumar.setDouble(1, importe);
                psSumar.setInt(2, idDestino);
                psSumar.executeUpdate();

                // 4. GUARDAR
                con.commit();
                System.out.println("[OK] Transferencia de " + String.format("%.2f", importe)
                        + " € hecha y guardada con COMMIT.");
            }
        } catch (SQLException e) {
            System.out.println("[X] Error: no se ha guardado nada. " + e.getMessage());
        }
    }
}
