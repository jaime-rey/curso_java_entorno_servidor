// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda.dao;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;
import com.cursojava.tienda.servicio.ServicioPrecios;

// La conexión abierta con MySQL
import java.sql.Connection;
// La sentencia SQL preparada
import java.sql.PreparedStatement;
// Las filas que nos devuelve un SELECT
import java.sql.ResultSet;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// La lista donde guardaremos los objetos Producto
import java.util.ArrayList;
import java.util.List;

public class MapeoProductosJDBC {

    // MÉTODO 1: lee TODA la tabla y devuelve una lista de objetos Producto.
    // No imprime nada: solo trae los datos. Qué hacer con ellos lo decide quien lo
    // llame
    public static List<Producto> obtenerTodosLosProductos() {
        // La lista empieza vacía
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            // Una vuelta por cada fila
            while (rs.next()) {
                // Leemos las 4 columnas de esta fila
                int id = rs.getInt("id_producto");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int stock = rs.getInt("stock");

                // EL MAPEO: con los 4 datos fabricamos un objeto Producto...
                Producto p = new Producto(id, nombre, precio, stock);
                // ... y lo guardamos en la lista
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("[X] Error al leer los productos: " + e.getMessage());
        }
        // La conexión ya está cerrada, pero los objetos siguen en la lista
        return lista;
    }

    // MÉTODO 2: busca UN producto por su número.
    // Devuelve el objeto Producto, o null si no existe
    public static Producto buscarPorId(int idBuscado) {
        // null = «ningún objeto». Si no lo encontramos, se queda así
        Producto encontrado = null;
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto WHERE id_producto = ?";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idBuscado);
            // Se cierra solo al cerrarse ps
            ResultSet rs = ps.executeQuery();

            // Por la clave primaria llega UNA fila o NINGUNA: basta con un if
            if (rs.next()) {
                encontrado = new Producto(rs.getInt("id_producto"), rs.getString("nombre"),
                        rs.getDouble("precio"), rs.getInt("stock"));
            }
        } catch (SQLException e) {
            System.out.println("[X] Error al buscar el producto: " + e.getMessage());
        }
        return encontrado;
    }

    public static void main() {
        // 1. Pedimos la lista: MySQL trabaja aquí y la conexión se cierra
        List<Producto> catalogo = obtenerTodosLosProductos();

        // 2. Desde aquí, solo Java: size() dice cuántos objetos hay
        System.out.println("=== CATÁLOGO (" + catalogo.size() + " productos) ===");

        // Para sumar el valor del almacén completo
        double valorAlmacen = 0;
        // for-each: una vuelta por cada objeto de la lista
        for (Producto p : catalogo) {
            // println llama solo a toString()
            System.out.println(p);
            valorAlmacen = valorAlmacen + p.getPrecio() * p.getStock();
        }
        System.out.println("Valor del almacén: " + String.format("%.2f", valorAlmacen) + " €");

        // 3. Buscamos un solo producto
        Producto buscado = buscarPorId(1);
        // ¡Siempre comprobar null antes de usarlo!
        if (buscado != null) {
            System.out
                    .println("Encontrado: ID: " + buscado.getIdProducto() + " | " + buscado.getNombre() + " | Con IVA: "
                            + String.format("%.2f", ServicioPrecios.precioConIva(buscado.getPrecio())) + " €");
        } else {
            System.out.println("[!] No existe ese producto.");
        }
    }
}
