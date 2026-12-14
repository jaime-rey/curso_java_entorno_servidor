package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ListarCuentasSeguro {
    public static void main() {
        // La consulta: todas las cuentas
        String sql = "SELECT id_cuenta, titular, saldo FROM cuenta";
        // TRY-WITH-RESOURCES: lo que se abre dentro de los paréntesis se cierra
        // SOLO al salir
        // Se separan con punto y coma (;) y el último no lo lleva
        try (
                // 1. Pedimos la conexión a nuestra clase ConexionBD
                Connection con = ConexionBD.obtenerConexion();
                // 2. Preparamos el SELECT
                PreparedStatement ps = con.prepareStatement(sql);
                // 3. Lo ejecutamos y recibimos las filas
                ResultSet rs = ps.executeQuery()) {
            System.out.println("=== CUENTAS DEL BANCO ===");
            // 4. Una vuelta por cada fila
            while (rs.next()) {
                int id = rs.getInt("id_cuenta");
                String titular = rs.getString("titular");
                double saldo = rs.getDouble("saldo");
                // %.2f escribe el número con 2 decimales
                System.out.println("Cuenta " + id + " | " + titular + " | "
                        + String.format("%.2f", saldo) + " €");
            }
            // ¡Fíjate! No hay ni un solo close(): Java cierra rs, ps y con aquí
        } catch (SQLException e) {
            // Si algo falla, los recursos YA están cerrados cuando llegamos aquí
            System.out.println("[X] Error al consultar las cuentas: "
                    + e.getMessage());
        }
    }
}
