package com.cursojava.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cursojava.modelo.Libro;

class LibroDAOTest {

    private final LibroDAO dao = new LibroDAO();

    // Cada test empieza con los 5 libros del script
    @BeforeEach
    void prepararBase() throws SQLException {
        BaseDatosPrueba.reiniciar();
    }

    @Test
    void insertarGuardaElLibroYPoneSuNumeroEnElObjeto() {
        Libro nuevo = new Libro("Aprende Spring Boot", "David Martín", 32.00);

        assertTrue(dao.insertar(nuevo));
        assertEquals(6, nuevo.getIdLibro());
        assertEquals(nuevo.toString(), dao.buscarPorId(6).toString());
    }

    @Test
    void listarTodosDevuelveLosLibrosOrdenadosPorNumero() {
        ArrayList<Libro> libros = dao.listarTodos();

        assertEquals(5, libros.size());
        for (int i = 0; i < libros.size(); i++) {
            assertEquals(i + 1, libros.get(i).getIdLibro());
        }
    }

    @Test
    void buscarPorIdDevuelveNullSiNoExiste() {
        assertEquals("Java Avanzado", dao.buscarPorId(4).getTitulo());
        assertNull(dao.buscarPorId(99));
    }

    @Test
    void buscarPorTituloEncuentraPorUnaParteDelTitulo() {
        ArrayList<Libro> libros = dao.buscarPorTitulo("Java");

        assertEquals(2, libros.size());
        assertEquals(1, libros.get(0).getIdLibro());
        assertEquals(4, libros.get(1).getIdLibro());
        assertTrue(dao.buscarPorTitulo("zzz").isEmpty());
    }

    @Test
    void actualizarPrecioCambiaSoloEseLibro() {
        assertTrue(dao.actualizarPrecio(1, 27.50));

        assertEquals(27.50, dao.buscarPorId(1).getPrecio(), 0.001);
        assertEquals(19.50, dao.buscarPorId(2).getPrecio(), 0.001);
        assertFalse(dao.actualizarPrecio(99, 10));
    }

    @Test
    void eliminarBorraElLibro() {
        assertTrue(dao.eliminar(4));

        assertNull(dao.buscarPorId(4));
        assertFalse(dao.eliminar(4));
    }

    @Test
    void eliminarUnLibroConPrestamosDevuelveFalse() {
        // La FOREIGN KEY de prestamo lo impide
        assertFalse(dao.eliminar(1));
        assertNotNull(dao.buscarPorId(1));
    }
}
