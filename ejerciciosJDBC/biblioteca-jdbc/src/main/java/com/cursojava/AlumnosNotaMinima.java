package com.cursojava;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Scanner;

public class AlumnosNotaMinima {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(AlumnosNotaMinima::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        BigDecimal nota = AcademiaConsola.nota(entrada, salida, "Nota mínima (0-10): ");
        try (Connection connection = conexion.abrir()) {
            mostrar(connection, nota, salida);
        }
    }

    static void mostrar(Connection connection, BigDecimal nota, PrintStream salida) throws SQLException {
        AcademiaConsola.validarNota(nota);
        String sql = "SELECT a.nombre, c.titulo, m.nota_final FROM matricula m "
                + "JOIN alumno a ON a.id_alumno = m.id_alumno JOIN curso c ON c.id_curso = m.id_curso "
                + "WHERE m.nota_final >= ? ORDER BY m.nota_final DESC, a.nombre, c.titulo";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, nota);
            try (ResultSet resultado = statement.executeQuery()) {
                int total = 0;
                while (resultado.next()) {
                    total++;
                    salida.printf(Locale.forLanguageTag("es-ES"), "%s - %s: %.2f%n",
                            resultado.getString("nombre"), resultado.getString("titulo"),
                            resultado.getBigDecimal("nota_final"));
                }
                if (total == 0) {
                    salida.println("[!] No hay matrículas con esa nota mínima.");
                } else {
                    salida.printf("Matrículas encontradas: %d%n", total);
                }
            }
        }
    }
}
