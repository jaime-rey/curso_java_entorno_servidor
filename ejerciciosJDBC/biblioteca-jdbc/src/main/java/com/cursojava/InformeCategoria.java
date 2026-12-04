package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class InformeCategoria {
    public static void main(String[] args) throws SQLException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Número de categoría: ");
        if (!scanner.hasNextInt()) {
            throw new IllegalArgumentException("La categoría debe ser un número entero.");
        }
        int categoria = scanner.nextInt();

        try (Connection connection = ConexionBasica.getConnection()) {
            connection.setCatalog("tienda_estadisticas");
            mostrarInforme(connection, categoria, System.out);
        }
    }

    static void mostrarInforme(Connection connection, int categoria, PrintStream salida) throws SQLException {
        String sql = "SELECT COUNT(*) AS productos, AVG(precio) AS media "
                + "FROM producto WHERE id_categoria = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, categoria);
            try (ResultSet resultado = statement.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException("La consulta del informe no devolvió resultados.");
                }
                int productos = resultado.getInt("productos");
                if (productos == 0) {
                    salida.printf("[!] La categoría %d no tiene productos.%n", categoria);
                } else {
                    salida.printf("Productos: %d%n", productos);
                    salida.printf(Locale.forLanguageTag("es-ES"), "Precio medio: %.2f €%n",
                            resultado.getBigDecimal("media"));
                }
            }
        }
    }
}
