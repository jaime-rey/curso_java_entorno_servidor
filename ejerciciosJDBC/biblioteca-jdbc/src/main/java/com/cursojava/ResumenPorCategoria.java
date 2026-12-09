package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class ResumenPorCategoria {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = ConexionBasica.getConnection("tienda_estadisticas")) {
            mostrarResumen(connection, System.out);
        }
    }

    static void mostrarResumen(Connection connection, PrintStream salida) throws SQLException {
        String sql = "SELECT categoria.nombre_categoria AS categoria, "
                + "COUNT(producto.id_producto) AS productos, "
                + "ROUND(AVG(producto.precio), 2) AS media "
                + "FROM categoria LEFT JOIN producto "
                + "ON categoria.id_categoria = producto.id_categoria "
                + "GROUP BY categoria.id_categoria, categoria.nombre_categoria "
                + "ORDER BY productos DESC, categoria.nombre_categoria";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {
            salida.println("=== PRODUCTOS POR CATEGORÍA ===");
            while (resultado.next()) {
                String categoria = resultado.getString("categoria");
                int productos = resultado.getInt("productos");
                if (productos == 0) {
                    salida.printf("%s: sin productos%n", categoria);
                } else {
                    salida.printf(Locale.forLanguageTag("es-ES"), "%s: %d productos, media %.2f €%n",
                            categoria, productos, resultado.getBigDecimal("media"));
                }
            }
        }
    }
}
