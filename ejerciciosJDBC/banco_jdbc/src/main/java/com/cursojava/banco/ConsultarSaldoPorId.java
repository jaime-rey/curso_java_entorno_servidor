package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
