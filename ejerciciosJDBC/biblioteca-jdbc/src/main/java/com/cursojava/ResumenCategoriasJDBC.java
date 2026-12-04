package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResumenCategoriasJDBC {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = ConexionBasica.getConnection()) {
            connection.setCatalog("tienda_estadisticas");
            mostrarResumen(connection, System.out);
        }
    }

    static void mostrarResumen(Connection connection, PrintStream salida) throws SQLException {
        String sql = "SELECT categoria.nombre_categoria, COUNT(producto.id_producto) AS productos, "
                + "COALESCE(SUM(producto.stock), 0) AS unidades "
                + "FROM categoria LEFT JOIN producto ON categoria.id_categoria = producto.id_categoria "
                + "GROUP BY categoria.id_categoria, categoria.nombre_categoria "
                + "ORDER BY unidades DESC, categoria.nombre_categoria";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {
            long totalUnidades = 0;
            while (resultado.next()) {
                int productos = resultado.getInt("productos");
                long unidades = resultado.getLong("unidades");
                salida.printf("%s: %d productos, %d unidades%s%n",
                        resultado.getString("nombre_categoria"), productos, unidades,
                        productos == 0 ? " (sin productos)" : "");
                totalUnidades += unidades;
            }
            salida.printf("Total de unidades: %d%n", totalUnidades);
        }
    }
}
