package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TotalDelBanco {

    public static void main() {
        // Dos cálculos del día 18 en una sola consulta, cada uno con su alias
        String sql = "SELECT COUNT(*) AS cuentas, SUM(saldo) AS total FROM cuenta";

        // Los tres recursos en el try: Java los cierra solos
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Un COUNT y un SUM devuelven UNA sola fila: basta con un if, no hace falta while
            if (rs.next()) {
                // Leemos las columnas por su alias
                int cuentas = rs.getInt("cuentas");
                double total = rs.getDouble("total");
                System.out.println("Cuentas: " + cuentas + " | Dinero total: "
                        + String.format("%.2f", total) + " ");
            }
        } catch (SQLException e) {
            System.out.println("[X] Error: " + e.getMessage());
        }
    }
}
