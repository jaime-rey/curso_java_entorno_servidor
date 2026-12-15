package com.cursojava;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class PonerNota {
    public static void main(String[] args) {
        AcademiaConsola.iniciar(PonerNota::ejecutar);
    }

    static void ejecutar(Scanner entrada, PrintStream salida, AcademiaConsola.Conexion conexion) throws SQLException {
        int alumno = AcademiaConsola.id(entrada, salida, "ID del alumno: ");
        int curso = AcademiaConsola.id(entrada, salida, "ID del curso: ");
        int nota;
        try {
            nota = Integer.parseInt(AcademiaConsola.leer(entrada, salida, "Nota entera (0-10): "));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La nota debe ser un entero entre 0 y 10.", e);
        }
        validarNota(nota);
        try (Connection connection = conexion.abrir()) {
            actualizar(connection, alumno, curso, nota, salida);
        }
    }

    static void actualizar(Connection connection, int alumno, int curso, int nota, PrintStream salida)
            throws SQLException {
        validarNota(nota);
        String sql = "UPDATE matricula SET nota_final = ? WHERE id_alumno = ? AND id_curso = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nota);
            statement.setInt(2, alumno);
            statement.setInt(3, curso);
            if (statement.executeUpdate() == 0) {
                salida.println("No existe esa matrícula.");
            } else {
                salida.println("Nota actualizada.");
            }
        }
    }

    private static void validarNota(int nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("La nota debe ser un entero entre 0 y 10.");
        }
    }
}
