// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class EliminarPorIdJDBC {

    // Borra el producto con ese número. true si se ha borrado una fila
    public static boolean eliminarPorId(int id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("[X] Error al borrar: " + e.getMessage());
            return false;
        }
    }

    public static void main() {
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Número del producto a borrar: ");
            int id = teclado.nextInt();

            if (eliminarPorId(id)) {
                System.out.println("[OK] Producto " + id + " borrado.");
            } else {
                System.out.println("[!] No existe el producto " + id + ". No se ha borrado nada.");
            }
        }
    }
}
