// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// Las filas que nos devuelve un SELECT
import java.sql.ResultSet;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// La lista donde guardamos los productos
import java.util.ArrayList;
// Para leer lo que escribe el usuario por teclado
import java.util.List;
import java.util.Scanner;

public class BuscarPorNombreJDBC {

    // Devuelve los productos cuyo nombre contiene el texto (LIKE con % a cada lado)
    public static List<Producto> buscarPorNombre(String texto) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto WHERE nombre LIKE ?";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {

            // El hueco se rellena con el texto entre comodines %
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Producto(rs.getInt("id_producto"), rs.getString("nombre"),
                            rs.getDouble("precio"), rs.getInt("stock")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[X] Error al buscar: " + e.getMessage());
        }
        return lista;
    }

    public static void main() {
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Texto a buscar en el nombre: ");
            String texto = teclado.nextLine();

            List<Producto> encontrados = buscarPorNombre(texto);
            if (encontrados.isEmpty()) {
                System.out.println("[!] No hay productos con «" + texto + "».");
            } else {
                for (Producto p : encontrados) {
                    System.out.println(p);
                }
            }
        }
    }
}
