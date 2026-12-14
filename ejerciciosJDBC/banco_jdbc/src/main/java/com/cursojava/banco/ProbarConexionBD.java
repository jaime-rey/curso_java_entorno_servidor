package com.cursojava.banco;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;

// Comprueba que ConexionBD consigue abrir la conexión con MySQL
public class ProbarConexionBD {

    public static void main() {
        // try con recursos: al salir del try, Java cierra la conexión solo
        try (Connection con = ConexionBD.obtenerConexion()) {
            System.out.println("[OK] Conectado a MySQL con ConexionBD.");
            // getCatalog() devuelve el nombre de la base de datos en uso
            System.out.println("Base de datos: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("[X] No se pudo conectar: " + e.getMessage());
        }
    }
}
