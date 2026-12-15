package com.cursojava;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class BoletinAlumno {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(BoletinAlumno::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        String email = AcademiaConsola.leer(entrada, salida, "Email del alumno: ");
        try (Connection connection = conexion.abrir()) {
            mostrar(connection, email, salida);
        }
    }

    static void mostrar(Connection connection, String email, PrintStream salida) throws SQLException {
        String sql = "SELECT a.nombre, c.titulo, m.nota_final FROM alumno a "
                + "LEFT JOIN matricula m ON m.id_alumno = a.id_alumno "
                + "LEFT JOIN curso c ON c.id_curso = m.id_curso WHERE a.email = ? ORDER BY c.titulo";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultado = statement.executeQuery()) {
                if (!resultado.next()) {
                    salida.println("No existe un alumno con ese email.");
                    return;
                }
                salida.println("Boletín de " + resultado.getString("nombre").toUpperCase(Locale.forLanguageTag("es-ES")));
                BigDecimal suma = BigDecimal.ZERO;
                int calificadas = 0;
                boolean matriculado = false;
                do {
                    String titulo = resultado.getString("titulo");
                    if (titulo != null) {
                        matriculado = true;
                        BigDecimal nota = resultado.getBigDecimal("nota_final");
                        if (nota == null) {
                            salida.printf("%s: Sin nota%n", titulo);
                        } else {
                            salida.printf(Locale.forLanguageTag("es-ES"), "%s: %.2f%n", titulo, nota);
                            suma = suma.add(nota);
                            calificadas++;
                        }
                    }
                } while (resultado.next());
                if (!matriculado) {
                    salida.println("[!] Sin matrículas.");
                }
                if (calificadas == 0) {
                    salida.println("Media: sin notas.");
                } else {
                    BigDecimal media = suma.divide(BigDecimal.valueOf(calificadas), 2, RoundingMode.HALF_UP);
                    salida.printf(Locale.forLanguageTag("es-ES"), "Media: %.2f%n", media);
                }
            }
        }
    }
}
