package com.cursojava;

import java.util.ArrayList;

import com.cursojava.dao.LibroDAO;
import com.cursojava.dao.PrestamoDAO;
import com.cursojava.dao.SocioDAO;
import com.cursojava.modelo.Libro;
import com.cursojava.modelo.Prestamo;
import com.cursojava.modelo.Socio;
import com.cursojava.utils.TecladoUtils;

// Aplicación de consola de la biblioteca.
// No tiene SQL: todo se lo pide a los tres DAO
public class AppBiblioteca {

    // Los DAO se crean una sola vez y los usan todos los métodos
    private static final LibroDAO LIBRO_DAO = new LibroDAO();
    private static final SocioDAO SOCIO_DAO = new SocioDAO();
    private static final PrestamoDAO PRESTAMO_DAO = new PrestamoDAO();

    public static void main(String[] args) {
        System.out.println("===== BIBLIOTECA =====");
        int opcion;

        // El menú se repite hasta elegir 0
        do {
            mostrarMenu();
            opcion = TecladoUtils.leerEnteroSeguro("Elige una opción: ");

            switch (opcion) {
                case 1 -> listarLibros();
                case 2 -> buscarLibro();
                case 3 -> altaLibro();
                case 4 -> listarSocios();
                case 5 -> altaSocio();
                case 6 -> prestarLibro();
                case 7 -> devolverLibro();
                case 8 -> verPrestamosActivos();
                case 9 -> buscarLibroPorTitulo();
                case 0 -> System.out.println("[OK] ¡Hasta pronto!");
                default -> System.out.println("[!] Esa opción no existe.");
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("----- MENÚ -----");
        System.out.println("1. Listar libros");
        System.out.println("2. Buscar un libro por número");
        System.out.println("3. Dar de alta un libro");
        System.out.println("4. Listar socios");
        System.out.println("5. Dar de alta un socio");
        System.out.println("6. Prestar un libro");
        System.out.println("7. Devolver un libro");
        System.out.println("8. Ver préstamos sin devolver");
        System.out.println("9. Buscar un libro por título");
        System.out.println("0. Salir");
    }

    // ---------- Opciones del menú ----------

    // Opción 1: cuántos libros hay y cada libro
    private static void listarLibros() {
        ArrayList<Libro> libros = LIBRO_DAO.listarTodos();
        System.out.println("=== LIBROS (" + libros.size() + ") ===");
        for (Libro libro : libros) {
            System.out.println(libro);
        }
    }

    // Opción 2: buscar un libro por su número
    private static void buscarLibro() {
        int id = TecladoUtils.leerEnteroSeguro("Número del libro: ");
        Libro libro = LIBRO_DAO.buscarPorId(id);
        if (libro == null) {
            System.out.println("[!] No existe ningún libro con el número " + id + ".");
        } else {
            System.out.println("[OK] " + libro);
        }
    }

    // Opción 3: pedir los datos de un libro nuevo y guardarlo
    private static void altaLibro() {
        String titulo = TecladoUtils.leerStringSeguro("Título: ");
        String autor = TecladoUtils.leerStringSeguro("Autor: ");
        double precio = TecladoUtils.leerDecimalSeguro("Precio de reposición: ");

        Libro libro = new Libro(titulo, autor, precio);
        if (LIBRO_DAO.insertar(libro)) {
            System.out.println("[OK] Guardado: " + libro);
        } else {
            System.out.println("[X] No se ha podido guardar.");
        }
    }

    // Opción 4: cuántos socios hay y cada socio
    private static void listarSocios() {
        ArrayList<Socio> socios = SOCIO_DAO.listarTodos();
        System.out.println("=== SOCIOS (" + socios.size() + ") ===");
        for (Socio socio : socios) {
            System.out.println(socio);
        }
    }

    // Opción 5: pedir los datos de un socio nuevo y guardarlo
    private static void altaSocio() {
        String nombre = TecladoUtils.leerStringSeguro("Nombre: ");
        String email = TecladoUtils.leerStringSeguro("Email: ");
        String ciudad = TecladoUtils.leerStringSeguro("Ciudad: ");

        // Si el email ya existe, insertar devuelve false
        Socio socio = new Socio(nombre, email, ciudad);
        if (SOCIO_DAO.insertar(socio)) {
            System.out.println("[OK] Guardado: " + socio);
        } else {
            System.out.println("[X] No se ha podido guardar.");
        }
    }

    // Opción 6: comprobar el socio y el libro y, si todo está bien, prestar
    private static void prestarLibro() {
        // Comprobar que el socio existe
        int idSocio = TecladoUtils.leerEnteroSeguro("Número del socio: ");
        Socio socio = SOCIO_DAO.buscarPorId(idSocio);
        if (socio == null) {
            System.out.println("[!] No existe ningún socio con el número " + idSocio + ".");
            return;
        }

        // Comprobar que el libro existe y está disponible
        int idLibro = TecladoUtils.leerEnteroSeguro("Número del libro: ");
        Libro libro = LIBRO_DAO.buscarPorId(idLibro);
        if (libro == null) {
            System.out.println("[!] No existe ningún libro con el número " + idLibro + ".");
            return;
        }
        if (!libro.isDisponible()) {
            System.out.println("[!] \"" + libro.getTitulo() + "\" ya está prestado.");
            return;
        }

        // Si falla, el aviso lo muestra el DAO
        if (PRESTAMO_DAO.prestar(idLibro, idSocio)) {
            System.out.println("[OK] \"" + libro.getTitulo() + "\" prestado a " + socio.getNombre() + ".");
        }
    }

    // Opción 7: devolver un libro con el número de su préstamo
    private static void devolverLibro() {
        int idPrestamo = TecladoUtils.leerEnteroSeguro("Número del préstamo: ");
        // Si no existe o ya está devuelto, el aviso lo muestra el DAO
        if (PRESTAMO_DAO.devolver(idPrestamo)) {
            System.out.println("[OK] Préstamo " + idPrestamo + " devuelto: el libro vuelve a estar disponible.");
        }
    }

    // Opción 8: cuántos préstamos hay sin devolver y cada préstamo
    private static void verPrestamosActivos() {
        ArrayList<Prestamo> prestamos = PRESTAMO_DAO.listarActivos();
        if (prestamos.isEmpty()) {
            System.out.println("[!] No hay préstamos sin devolver.");
            return;
        }
        System.out.println("=== PRÉSTAMOS SIN DEVOLVER (" + prestamos.size() + ") ===");
        for (Prestamo prestamo : prestamos) {
            System.out.println(prestamo);
        }
    }

    // Opción 9: buscar los libros cuyo título contiene un texto
    private static void buscarLibroPorTitulo() {
        String texto = TecladoUtils.leerStringSeguro("Título o parte del título: ");
        ArrayList<Libro> libros = LIBRO_DAO.buscarPorTitulo(texto);
        if (libros.isEmpty()) {
            System.out.println("[!] No hay ningún libro con \"" + texto + "\" en el título.");
            return;
        }
        System.out.println("=== LIBROS ENCONTRADOS (" + libros.size() + ") ===");
        for (Libro libro : libros) {
            System.out.println(libro);
        }
    }
}
