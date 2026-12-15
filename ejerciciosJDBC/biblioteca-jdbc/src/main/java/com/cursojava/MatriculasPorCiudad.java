package com.cursojava;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class MatriculasPorCiudad {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(MatriculasPorCiudad::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        String ciudad = AcademiaConsola.leer(entrada, salida, "Ciudad: ");
        try (Connection connection = conexion.abrir()) {
            mostrar(connection, ciudad, salida);
        }
    }

    static void mostrar(Connection connection, String ciudad, PrintStream salida) throws SQLException {
        String sql = "SELECT a.nombre, c.titulo, m.nota_final FROM matricula m "
                + "JOIN alumno a ON m.id_alumno = a.id_alumno JOIN curso c ON m.id_curso = c.id_curso "
                + "WHERE a.ciudad = ? ORDER BY a.nombre, c.titulo";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ciudad);
            try (ResultSet resultado = statement.executeQuery()) {
                int total = 0;
                while (resultado.next()) {
                    total++;
                    BigDecimal nota = resultado.getBigDecimal("nota_final");
                    if (nota == null) {
                        salida.printf("- %s | %s | sin nota%n", resultado.getString("nombre"),
                                resultado.getString("titulo"));
                    } else {
                        salida.printf(Locale.forLanguageTag("es-ES"), "- %s | %s | nota %.2f%n",
                                resultado.getString("nombre"), resultado.getString("titulo"), nota);
                    }
                }
                if (total == 0) {
                    salida.printf("[!] No hay matrículas de alumnos de %s.%n", ciudad);
                } else {
                    salida.printf("Matrículas encontradas: %d%n", total);
                }
            }
        }
    }
}
