package com.cursojava.tienda;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import utils.*;

public class FiltrarPorPrecioJDBC {

    // Devuelve los productos con precio <= precioMaximo, del más barato al más caro
    public static List<Producto> buscarMasBaratosQue(double precioMaximo) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto "
                + "WHERE precio <= ? ORDER BY precio";

        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, precioMaximo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Producto(rs.getInt("id_producto"), rs.getString("nombre"),
                            rs.getDouble("precio"), rs.getInt("stock")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[X] Error al filtrar: " + e.getMessage());
        }
        return lista;
    }

    public static void main() {
        List<Producto> baratos = buscarMasBaratosQue(50);

        System.out.println("=== PRODUCTOS DE 50 € O MENOS ===");
        for (Producto p : baratos) {
            System.out.println(p);
        }
        System.out.println("Productos de 50 € o menos: " + baratos.size());

        double precioMaximo = Teclado.pedirDecimal("Introduce el precio máximo: ", 0, Double.MAX_VALUE);
        List<Producto> filtrados = buscarMasBaratosQue(precioMaximo);
        System.out.println("=== PRODUCTOS DE " + precioMaximo + " € O MENOS ===");
        for (Producto p : filtrados) {
            System.out.println(p);
        }
        System.out.println("Productos de " + precioMaximo + " € o menos: " + filtrados.size());

    }
}
