package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class CursosSobreMediaJDBC {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(CursosSobreMediaJDBC::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        try (Connection connection = conexion.abrir()) {
            mostrar(connection, salida);
        }
    }

    static void mostrar(Connection connection, PrintStream salida) throws SQLException {
        String sql = "SELECT titulo, horas, precio FROM curso WHERE precio > (SELECT AVG(precio) FROM curso) "
                + "ORDER BY precio DESC, titulo";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {
            boolean encontrado = false;
            salida.println("=== CURSOS CON PRECIO SUPERIOR A LA MEDIA ===");
            while (resultado.next()) {
                encontrado = true;
                salida.printf(Locale.forLanguageTag("es-ES"), "%s (%d h) -> %.2f €%n",
                        resultado.getString("titulo"), resultado.getInt("horas"), resultado.getBigDecimal("precio"));
            }
            if (!encontrado) {
                salida.println("No hay cursos por encima del precio medio.");
            }
        }
    }
}
