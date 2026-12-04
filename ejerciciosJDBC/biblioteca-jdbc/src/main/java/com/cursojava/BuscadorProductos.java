package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class BuscadorProductos {
    public static void main(String[] args) throws SQLException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Buscar producto: ");
        String texto = scanner.nextLine();

        try (Connection connection = ConexionBasica.getConnection()) {
            connection.setCatalog("tienda_estadisticas");
            buscar(connection, texto, System.out);
        }
    }

    static void buscar(Connection connection, String texto, PrintStream salida) throws SQLException {
        String sql = "SELECT nombre, precio FROM producto WHERE nombre LIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + texto + "%");
            try (ResultSet resultado = statement.executeQuery()) {
                int encontrados = 0;
                while (resultado.next()) {
                    salida.printf(Locale.forLanguageTag("es-ES"), "%s - %.2f €%n",
                            resultado.getString("nombre"), resultado.getBigDecimal("precio"));
                    encontrados++;
                }
                if (encontrados == 0) {
                    salida.println("[!] No se encontraron productos.");
                }
                salida.printf("Productos encontrados: %d%n", encontrados);
            }
        }
    }
}
