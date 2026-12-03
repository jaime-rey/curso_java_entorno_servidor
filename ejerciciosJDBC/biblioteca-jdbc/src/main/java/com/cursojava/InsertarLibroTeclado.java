package com.cursojava;

import java.nio.charset.Charset;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Scanner;

import com.cursojava.model.Libro;

public class InsertarLibroTeclado {

    public static void main(String[] args) {
        Charset inputCharset = ConsoleIO.configure();
        try (Scanner scanner = new Scanner(System.in, inputCharset)) {
            System.out.print("ID del libro: ");
            int idLibro;
            try {
                idLibro = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("El ID debe ser un número entero.");
                return;
            }

            System.out.print("Título: ");
            String titulo = scanner.nextLine();

            System.out.print("Autor: ");
            String autor = scanner.nextLine();

            Libro nuevo = new Libro(idLibro, titulo, autor, true);
            try {
                int filas = InsertarLibro.insertar(nuevo);
                System.out.println("Filas insertadas: " + filas);
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un libro con id " + idLibro);
            } catch (SQLException e) {
                System.out.println("Error al insertar el libro: " + e.getMessage());
            }
        }
    }
}
