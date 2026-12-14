// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda.dao;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia INSERT con huecos ?
import java.sql.PreparedStatement;
// Para leer el número que ha puesto MySQL
import java.sql.ResultSet;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// De aquí sale la constante RETURN_GENERATED_KEYS
import java.sql.Statement;

public class InsertarConIdGenerado {

    // Inserta el producto en MySQL y le apunta dentro el número que le ha tocado
    public static boolean insertarProducto(Producto nuevo) {
        // No escribimos id_producto: lo pone MySQL
        String sql = "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)";

        // PASO 1: RETURN_GENERATED_KEYS = «MySQL, cuando insertes, dime qué número has puesto»
        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Los datos salen del objeto, con sus getters
            ps.setString(1, nuevo.getNombre());
            ps.setDouble(2, nuevo.getPrecio());
            ps.setInt(3, nuevo.getStock());
            int filas = ps.executeUpdate();

            // PASO 2: getGeneratedKeys() devuelve el número nuevo, como si fuera un SELECT de una fila
            ResultSet rsClaves = ps.getGeneratedKeys();
            if (rsClaves.next()) {
                // Columna 1: el número que ha puesto MySQL
                int idNuevo = rsClaves.getInt(1);
                // Lo guardamos DENTRO del objeto con el setter
                nuevo.setIdProducto(idNuevo);
            }

            // true si se ha insertado 1 fila
            return filas == 1;
        } catch (SQLException e) {
            System.out.println("[X] Error al insertar: " + e.getMessage());
            return false;
        }
    }

    public static void main() {
        // Un producto nuevo: el constructor 2 le pone el número 0
        Producto webcam = new Producto("Webcam Full HD", 49.90, 12);
        System.out.println("Antes de insertar: " + webcam);

        if (insertarProducto(webcam)) {
            // El mismo objeto, ahora con el número que le ha dado MySQL
            System.out.println("Después de insertar: " + webcam);
            System.out.println("[OK] MySQL le ha dado el número " + webcam.getIdProducto() + ".");
        }
    }
}
