// El paquete (la carpeta) donde está esta clase
package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// Las filas que nos devuelve un SELECT
import java.sql.ResultSet;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class ConsultarSaldoPorId {

    public static void main() {
        String sql = "SELECT titular, saldo FROM cuenta WHERE id_cuenta = ?";

        // El Scanner también va en el try: se cierra solo al final
        try (Scanner teclado = new Scanner(System.in);
                Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Número de cuenta: ");
            int id = teclado.nextInt();

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // Como mucho hay una fila: basta con un if
                if (rs.next()) {
                    System.out.println("Titular: " + rs.getString("titular") + " | Saldo: "
                            + String.format("%.2f", rs.getDouble("saldo")) + " €");
                } else {
                    System.out.println("[!] No existe la cuenta " + id);
                }
            }
        } catch (SQLException e) {
            System.out.println("[X] Error: " + e.getMessage());
        }
    }
}
