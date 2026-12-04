package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class TopCaros {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = ConexionBasica.getConnection()) {
            connection.setCatalog("tienda_estadisticas");
            mostrarTop(connection, System.out);
        }
    }

    static void mostrarTop(Connection connection, PrintStream salida) throws SQLException {
        String sql = "SELECT nombre, precio FROM producto ORDER BY precio DESC LIMIT 3";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {
            salida.println("=== TOP 3 DE LOS MÁS CAROS ===");
            int puesto = 1;
            while (resultado.next()) {
                salida.printf(Locale.forLanguageTag("es-ES"), "%d. %s - %.2f €%n",
                        puesto++, resultado.getString("nombre"), resultado.getBigDecimal("precio"));
            }
        }
    }
}
