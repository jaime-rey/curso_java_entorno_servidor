package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class EstadisticasTiendaJDBC {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = ConexionBasica.getConnection("tienda_estadisticas")) {
            mostrarEstadisticas(connection, System.out);
        }
    }

    static void mostrarEstadisticas(Connection connection, PrintStream salida) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, SUM(stock) AS unidades, AVG(precio) AS media, MAX(precio) AS maximo FROM producto";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {
            if (resultado.next()) {
                salida.println("=== INFORME DE LA TIENDA (MYSQL -> JAVA) ===");
                salida.printf("Artículos en el catálogo: %d%n", resultado.getInt("total"));
                salida.printf("Unidades en el almacén: %d%n", resultado.getInt("unidades"));
                salida.printf(Locale.forLanguageTag("es-ES"), "Precio medio: %.2f €%n",
                        resultado.getBigDecimal("media"));
                salida.printf(Locale.forLanguageTag("es-ES"), "Producto más caro: %.2f €%n",
                        resultado.getBigDecimal("maximo"));
            } else {
                throw new SQLException("La consulta de estadísticas no devolvió resultados.");
            }
        }
    }
}
