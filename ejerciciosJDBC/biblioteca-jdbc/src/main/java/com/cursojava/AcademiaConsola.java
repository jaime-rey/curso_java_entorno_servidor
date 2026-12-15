package com.cursojava;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

final class AcademiaConsola {
    @FunctionalInterface
    interface Conexion {
        Connection abrir() throws SQLException;
    }

    @FunctionalInterface
    interface Operacion {
        void ejecutar(Scanner entrada, PrintStream salida, Conexion conexion) throws SQLException;
    }

    private AcademiaConsola() {
    }

    static void iniciar(Operacion operacion) {
        try (Scanner entrada = new Scanner(System.in, ConsoleIO.configure())) {
            operacion.ejecutar(entrada, System.out, () -> ConexionBasica.getConnection("academia_pro"));
        } catch (IllegalArgumentException | SQLException e) {
            System.err.println("No se pudo completar la operación: " + e.getMessage());
        }
    }

    static String leer(Scanner entrada, PrintStream salida, String mensaje) {
        salida.print(mensaje);
        if (!entrada.hasNextLine()) {
            throw new IllegalArgumentException("Faltan datos de entrada.");
        }
        String valor = entrada.nextLine().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El dato no puede estar vacío.");
        }
        return valor;
    }

    static int id(Scanner entrada, PrintStream salida, String mensaje) {
        try {
            int valor = Integer.parseInt(leer(entrada, salida, mensaje));
            if (valor > 0) {
                return valor;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El identificador debe ser un entero positivo.", e);
        }
        throw new IllegalArgumentException("El identificador debe ser un entero positivo.");
    }

    static BigDecimal nota(Scanner entrada, PrintStream salida, String mensaje) {
        BigDecimal valor;
        try {
            valor = new BigDecimal(leer(entrada, salida, mensaje).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La nota debe ser un número entre 0 y 10.", e);
        }
        validarNota(valor);
        return valor;
    }

    static void validarNota(BigDecimal nota) {
        if (nota == null || nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("La nota debe estar entre 0 y 10.");
        }
    }
}
