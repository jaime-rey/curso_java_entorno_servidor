package com.cursojava;

import java.nio.charset.Charset;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Scanner;

import com.cursojava.model.Usuario;

public class InsertarUsuarioTeclado {

    public static void main(String[] args) {
        Charset inputCharset = ConsoleIO.configure();
        try (Scanner scanner = new Scanner(System.in, inputCharset)) {
            System.out.print("ID del usuario: ");
            int idUsuario;
            try {
                idUsuario = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("El ID debe ser un número entero.");
                return;
            }

            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();

            System.out.print("Email: ");
            String email = scanner.nextLine();

            Usuario usuario = new Usuario(idUsuario, nombre, email);
            try {
                int filas = InsertarUsuario.insertar(usuario);
                System.out.println("Filas insertadas: " + filas);
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Ya existe un usuario con id " + usuario.getIdUsuario());
            } catch (SQLException e) {
                System.out.println("Error al insertar el usuario: " + e.getMessage());
            }
        }
    }
}
