// El paquete (la carpeta) donde está esta clase
package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class IngresoEnCuenta {

    public static void main() {
        // Un solo paso: no hace falta transacción
        String sql = "UPDATE cuenta SET saldo = saldo + ? WHERE id_cuenta = ?";

        try (Scanner teclado = new Scanner(System.in);
                Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Número de cuenta: ");
            int id = teclado.nextInt();
            System.out.print("Importe a ingresar (€): ");
            double importe = teclado.nextDouble();

            ps.setDouble(1, importe);
            ps.setInt(2, id);
            // Si la cuenta no existe, el UPDATE cambia 0 filas
            int filas = ps.executeUpdate();

            if (filas == 1) {
                System.out.println("[OK] Ingresados " + String.format("%.2f", importe) + " € en la cuenta " + id);
            } else {
                System.out.println("[!] No existe la cuenta " + id + ". No se ha ingresado nada.");
            }
        } catch (SQLException e) {
            System.out.println("[X] Error: " + e.getMessage());
        }
    }
}
