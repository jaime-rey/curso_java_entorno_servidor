package com.cursojava;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class MatricularAlumno {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(MatricularAlumno::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        int alumno = AcademiaConsola.id(entrada, salida, "ID del alumno: ");
        int curso = AcademiaConsola.id(entrada, salida, "ID del curso: ");
        try (Connection connection = conexion.abrir()) {
            matricular(connection, alumno, curso, salida);
        }
    }

    static void matricular(Connection connection, int alumno, int curso, PrintStream salida) throws SQLException {
        String insertar = "INSERT INTO matricula (id_alumno, id_curso, fecha_matricula) VALUES (?, ?, CURRENT_DATE)";
        try (PreparedStatement statement = connection.prepareStatement(insertar)) {
            statement.setInt(1, alumno);
            statement.setInt(2, curso);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No se pudo insertar la matrícula.");
            }
        }
        salida.println("Matrícula insertada.");
        String consulta = "SELECT c.titulo, m.nota_final FROM matricula m "
                + "JOIN curso c ON c.id_curso = m.id_curso WHERE m.id_alumno = ? ORDER BY c.titulo";
        try (PreparedStatement statement = connection.prepareStatement(consulta)) {
            statement.setInt(1, alumno);
            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    BigDecimal nota = resultado.getBigDecimal("nota_final");
                    if (nota == null) {
                        salida.printf("%s: Sin nota%n", resultado.getString("titulo"));
                    } else {
                        salida.printf(Locale.forLanguageTag("es-ES"), "%s: %.2f%n",
                                resultado.getString("titulo"), nota);
                    }
                }
            }
        }
    }
}
