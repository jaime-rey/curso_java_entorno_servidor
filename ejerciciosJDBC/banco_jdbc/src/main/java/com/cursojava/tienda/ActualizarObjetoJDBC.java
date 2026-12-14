// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;

public class ActualizarObjetoJDBC {

    // Guarda en MySQL los datos del objeto (nombre, precio y stock) según su id
    public static boolean actualizarProducto(Producto p) {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, stock = ? WHERE id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {

            // Los datos salen del objeto, con sus getters
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getIdProducto());

            // true si ha cambiado 1 fila
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("[X] Error al actualizar: " + e.getMessage());
            return false;
        }
    }

    public static void main() {
        // Traemos el producto 1 de MySQL
        Producto p = MapeoProductosJDBC.buscarPorId(1);
        if (p == null) {
            System.out.println("[!] No existe el producto 1.");
            return;
        }
        System.out.println("Antes: " + p);

        // Cambiamos el precio en el objeto (todavía no en MySQL)
        p.setPrecio(64.95);

        // Lo guardamos y lo volvemos a leer para comprobarlo
        if (actualizarProducto(p)) {
            System.out.println("[OK] Guardado en MySQL.");
        }
        System.out.println("Leído de nuevo: " + MapeoProductosJDBC.buscarPorId(1));
    }
}
