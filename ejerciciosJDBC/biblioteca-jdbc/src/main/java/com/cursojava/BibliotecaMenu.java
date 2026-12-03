package com.cursojava;

import java.nio.charset.Charset;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.cursojava.dao.LibroDAO;
import com.cursojava.dao.PrestamoDAO;
import com.cursojava.dao.UsuarioDAO;
import com.cursojava.exception.EntidadNoEncontradaException;
import com.cursojava.model.Libro;
import com.cursojava.model.Prestamo;
import com.cursojava.model.Usuario;

public class BibliotecaMenu {

    private static final int MENU_CELL_WIDTH = 23;
    private static final int MENU_INNER_WIDTH = MENU_CELL_WIDTH * 3 + 8;

    public static void main(String[] args) {
        Charset inputCharset = ConsoleIO.configure();
        try (Scanner scanner = new Scanner(System.in, inputCharset)) {
            while (true) {
                mostrarMenu();
                int opcion = leerEntero(scanner, "Opción: ");
                if (opcion == 0) {
                    System.out.println("Hasta luego.");
                    return;
                }

                try {
                    ejecutarOpcion(opcion, scanner);
                } catch (EntidadNoEncontradaException e) {
                    System.out.println("No se pudo completar la operación: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("No se pudo completar la operación: " + e.getMessage());
                }
                System.out.println();
            }
        }
    }

    private static void mostrarMenu() {
        imprimirBorde();
        System.out.printf("|%s|%n", centrar("BIBLIOTECA", MENU_INNER_WIDTH));
        imprimirBorde();
        imprimirFila("USUARIOS", "LIBROS", "PRÉSTAMOS");
        imprimirFila("1. Listar usuarios", "2. Listar libros", "3. Listar préstamos");
        imprimirFila("4. Añadir usuario", "5. Añadir libro", "6. Añadir préstamo");
        imprimirFila("7. Borrar usuario", "8. Borrar libro", "9. Devolver préstamo");
        imprimirFila("10. Modificar usuario", "11. Modificar libro", "12. Modificar préstamo");
        imprimirFila("13. Buscar por ID", "14. Libros disponibles", "15. Buscar por autor");
        imprimirBorde();
        imprimirFila("0. Salir", "", "");
        imprimirBorde();
        System.out.printf("|%s|%n", centrar("Al devolver, el préstamo se conserva en el historial.", MENU_INNER_WIDTH));
        imprimirBorde();
    }

    private static void imprimirBorde() {
        String division = "+";
        for (int columna = 0; columna < 3; columna++) {
            division += "-".repeat(MENU_CELL_WIDTH + 2) + "+";
        }
        System.out.println(division);
    }

    private static void imprimirFila(String usuarios, String libros, String prestamos) {
        System.out.printf("| %-23s | %-23s | %-23s |%n", usuarios, libros, prestamos);
    }

    private static String centrar(String texto, int ancho) {
        int espaciosIzquierda = (ancho - texto.length()) / 2;
        return " ".repeat(espaciosIzquierda)
                + texto
                + " ".repeat(ancho - espaciosIzquierda - texto.length());
    }

    private static void ejecutarOpcion(int opcion, Scanner scanner)
            throws SQLException, EntidadNoEncontradaException {
        switch (opcion) {
            case 1 -> listarUsuarios();
            case 2 -> listarLibros(LibroDAO.listar());
            case 3 -> listarPrestamos();
            case 4 -> insertarUsuario(scanner);
            case 5 -> insertarLibro(scanner);
            case 6 -> insertarPrestamo(scanner);
            case 7 -> borrarUsuario(scanner);
            case 8 -> borrarLibro(scanner);
            case 9 -> devolverPrestamo(scanner);
            case 10 -> modificarUsuario(scanner);
            case 11 -> modificarLibro(scanner);
            case 12 -> modificarPrestamo(scanner);
            case 13 -> buscarUsuario(scanner);
            case 14 -> listarLibros(LibroDAO.listarDisponibles());
            case 15 -> buscarLibrosPorAutor(scanner);
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void listarUsuarios() throws SQLException {
        List<Usuario> usuarios = UsuarioDAO.listar();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios.");
            return;
        }
        for (Usuario usuario : usuarios) {
            System.out.printf("%d | %s | %s%n",
                    usuario.getIdUsuario(), usuario.getNombre(), usuario.getEmail());
        }
    }

    private static void listarLibros(List<Libro> libros) {
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros.");
            return;
        }
        for (Libro libro : libros) {
            System.out.printf("%d | %s | %s | %s%n",
                    libro.getIdLibro(),
                    libro.getTitulo(),
                    libro.getAutor(),
                    libro.isDisponible() ? "Disponible" : "Prestado");
        }
    }

    private static void listarPrestamos() throws SQLException {
        List<Prestamo> prestamos = PrestamoDAO.listar();
        if (prestamos.isEmpty()) {
            System.out.println("No hay préstamos.");
            return;
        }
        for (Prestamo prestamo : prestamos) {
            String estado = prestamo.getFechaDevolucion() == null
                    ? "Activo"
                    : "Devuelto el " + prestamo.getFechaDevolucion();
            System.out.printf("%d | %s (libro %d) | %s (usuario %d) | préstamo: %s | %s%n",
                    prestamo.getIdPrestamo(),
                    prestamo.getTituloLibro(),
                    prestamo.getIdLibro(),
                    prestamo.getNombreUsuario(),
                    prestamo.getIdUsuario(),
                    prestamo.getFechaPrestamo(),
                    estado);
        }
    }

    private static void insertarUsuario(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del usuario: ");
        String nombre = leerTexto(scanner, "Nombre: ");
        String email = leerTexto(scanner, "Email: ");
        int filas = UsuarioDAO.insertar(new Usuario(id, nombre, email));
        System.out.println(filas == 1 ? "Usuario insertado." : "No se insertó ningún usuario.");
    }

    private static void insertarLibro(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del libro: ");
        String titulo = leerTexto(scanner, "Título: ");
        String autor = leerTexto(scanner, "Autor: ");
        int filas = LibroDAO.insertar(new Libro(id, titulo, autor, true));
        System.out.println(filas == 1 ? "Libro insertado como disponible." : "No se insertó ningún libro.");
    }

    private static void insertarPrestamo(Scanner scanner) throws SQLException, EntidadNoEncontradaException {
        int idPrestamo = leerEntero(scanner, "ID del préstamo: ");
        int idLibro = leerEntero(scanner, "ID del libro: ");
        int idUsuario = leerEntero(scanner, "ID del usuario: ");
        LocalDate fecha = leerFecha(scanner, "Fecha del préstamo (AAAA-MM-DD): ");
        Prestamo prestamo = new Prestamo(idPrestamo, idLibro, idUsuario, fecha, null);
        PrestamoDAO.insertar(prestamo);
        System.out.println("Préstamo registrado; el libro queda marcado como no disponible.");
    }

    private static void borrarUsuario(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del usuario que se borrará: ");
        int filas = UsuarioDAO.eliminar(id);
        System.out.println(filas == 1 ? "Usuario borrado." : "No existe ese usuario.");
    }

    private static void borrarLibro(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del libro que se borrará: ");
        int filas = LibroDAO.eliminar(id);
        System.out.println(filas == 1 ? "Libro borrado." : "No existe ese libro.");
    }

    private static void devolverPrestamo(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del préstamo que se devolverá: ");
        PrestamoDAO.devolver(id);
        System.out.println("Devolución registrada; el préstamo se conserva en el historial.");
    }

    private static void modificarUsuario(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del usuario que se modificará: ");
        String nombre = leerTexto(scanner, "Nuevo nombre: ");
        String email = leerTexto(scanner, "Nuevo email: ");
        int filas = UsuarioDAO.actualizar(new Usuario(id, nombre, email));
        System.out.println(filas == 1 ? "Usuario actualizado." : "No existe ese usuario.");
    }

    private static void modificarLibro(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del libro que se modificará: ");
        String titulo = leerTexto(scanner, "Nuevo título: ");
        String autor = leerTexto(scanner, "Nuevo autor: ");
        int filas = LibroDAO.actualizar(new Libro(id, titulo, autor, false));
        System.out.println(filas == 1
                ? "Libro actualizado. La disponibilidad solo cambia al registrar/devolver préstamos."
                : "No existe ese libro.");
    }

    private static void modificarPrestamo(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del préstamo que se modificará: ");
        int idUsuario = leerEntero(scanner, "Nuevo ID del usuario: ");
        LocalDate fecha = leerFecha(scanner, "Nueva fecha del préstamo (AAAA-MM-DD): ");
        int filas = PrestamoDAO.actualizar(id, idUsuario, fecha);
        System.out.println(filas == 1
                ? "Préstamo actualizado. El libro asociado no se modifica para conservar el historial."
                : "No existe ese préstamo.");
    }

    private static void buscarUsuario(Scanner scanner) throws SQLException {
        int id = leerEntero(scanner, "ID del usuario: ");
        Optional<Usuario> usuario = UsuarioDAO.buscarPorId(id);
        if (usuario.isPresent()) {
            Usuario encontrado = usuario.get();
            System.out.printf("%d | %s | %s%n",
                    encontrado.getIdUsuario(), encontrado.getNombre(), encontrado.getEmail());
        } else {
            System.out.println("No existe ese usuario.");
        }
    }

    private static void buscarLibrosPorAutor(Scanner scanner) throws SQLException {
        String autor = leerTexto(scanner, "Autor o parte del nombre: ");
        listarLibros(LibroDAO.buscarPorAutor(autor));
    }

    private static String leerTexto(Scanner scanner, String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private static int leerEntero(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero.");
            }
        }
    }

    private static LocalDate leerFecha(Scanner scanner, String mensaje) {
        while (true) {
            String fecha = leerTexto(scanner, mensaje);
            try {
                return LocalDate.parse(fecha);
            } catch (DateTimeParseException e) {
                System.out.println("Formato de fecha no válido; usa AAAA-MM-DD.");
            }
        }
    }
}
