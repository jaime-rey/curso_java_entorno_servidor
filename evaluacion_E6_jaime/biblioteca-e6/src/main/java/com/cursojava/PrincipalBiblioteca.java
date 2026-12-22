package com.cursojava;

import java.util.ArrayList;

import com.cursojava.dao.LibroDAO;
import com.cursojava.modelo.Libro;

// Programa de prueba: recorre el ciclo CRUD de los libros.
// No tiene SQL: todo se lo pide a LibroDAO
public class PrincipalBiblioteca {

    public static void main(String[] args) {
        LibroDAO dao = new LibroDAO();

        // 1. Insertar: el DAO deja el número nuevo dentro del objeto
        System.out.println("=== 1. INSERTAR UN LIBRO NUEVO ===");
        Libro nuevo = new Libro("Aprende Spring Boot", "David Martín", 32.00);
        if (!dao.insertar(nuevo)) {
            // Sin el libro nuevo no se pueden hacer los pasos siguientes
            System.out.println("[X] No se ha podido guardar el libro.");
            return;
        }
        System.out.println("[OK] Guardado: " + nuevo);
        int id = nuevo.getIdLibro();

        // 2. Listar todos los libros y contar cuántos hay
        System.out.println("=== 2. LISTADO DE LIBROS ===");
        ArrayList<Libro> libros = dao.listarTodos();
        for (Libro libro : libros) {
            System.out.println(libro);
        }
        System.out.println("Total: " + libros.size() + " libros");

        // 3. Buscar el libro nuevo por su número
        System.out.println("=== 3. BUSCAR POR NÚMERO ===");
        Libro encontrado = dao.buscarPorId(id);
        if (encontrado != null) {
            System.out.println("[OK] Encontrado: " + encontrado);
        } else {
            System.out.println("[!] No existe ningún libro con el número " + id + ".");
        }

        // 4. Actualizar el precio y volver a leer el libro de MySQL para comprobarlo
        System.out.println("=== 4. ACTUALIZAR EL PRECIO ===");
        if (dao.actualizarPrecio(id, 27.50)) {
            System.out.println("[OK] Precio actualizado: " + dao.buscarPorId(id));
        } else {
            System.out.println("[X] No se ha podido actualizar el precio.");
        }

        // 5. Eliminar el libro y comprobar que ya no existe
        System.out.println("=== 5. ELIMINAR EL LIBRO DE PRUEBA ===");
        if (dao.eliminar(id)) {
            System.out.println("[OK] Libro " + id + " eliminado.");
        } else {
            System.out.println("[X] No se ha podido eliminar el libro " + id + ".");
        }
        if (dao.buscarPorId(id) == null) {
            System.out.println("[OK] Ya no existe: quedan " + dao.listarTodos().size() + " libros.");
        } else {
            System.out.println("[X] El libro " + id + " sigue existiendo.");
        }
    }
}
