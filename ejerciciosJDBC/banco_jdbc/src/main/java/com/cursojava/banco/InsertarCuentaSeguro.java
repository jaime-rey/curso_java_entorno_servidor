package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InsertarCuentaSeguro {

    public static void main() {
        // INSERT con tres huecos ?: el número, el titular y el saldo
        String sqlInsertar = "INSERT INTO cuenta (id_cuenta, titular, saldo) VALUES (?, ?, ?)";
        // Después miramos la fila que acabamos de insertar
        String sqlMostrar = "SELECT id_cuenta, titular, saldo FROM cuenta WHERE id_cuenta = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement psInsertar = con.prepareStatement(sqlInsertar);
                PreparedStatement psMostrar = con.prepareStatement(sqlMostrar)) {

            // Rellenamos los huecos en orden: 1 = número, 2 = titular, 3 = saldo
            psInsertar.setInt(1, 3);
            psInsertar.setString(2, "Laura Gómez");
            psInsertar.setDouble(3, 300.00);
            int filas = psInsertar.executeUpdate();
            System.out.println("[OK] Filas insertadas: " + filas);

            // Mostramos la cuenta nueva
            psMostrar.setInt(1, 3);
            try (ResultSet rs = psMostrar.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Cuenta " + rs.getInt("id_cuenta") + " | "
                            + rs.getString("titular") + " | "
                            + String.format("%.2f", rs.getDouble("saldo")) + " €");
                }
            }
        } catch (SQLException e) {
            // Si ya existe la cuenta 3, aquí sale Duplicate entry '3' for key
            // 'cuenta.PRIMARY'
            System.out.println("[X] No se pudo insertar: " + e.getMessage());
        }
    }
}
