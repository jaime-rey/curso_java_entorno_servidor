package com.cursojava.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cursojava.modelo.Prestamo;

class PrestamoDAOTest {

    private final PrestamoDAO dao = new PrestamoDAO();
    private final LibroDAO libroDAO = new LibroDAO();

    // Cada test empieza con los 3 préstamos del script (el 1 y el 3, sin devolver)
    @BeforeEach
    void prepararBase() throws SQLException {
        BaseDatosPrueba.reiniciar();
    }

    @Test
    void listarActivosTraeElTituloYElNombre() {
        ArrayList<Prestamo> activos = dao.listarActivos();

        assertEquals(2, activos.size());
        assertEquals("Préstamo #1 | Servidores con Node.js -> Laura Gil | desde 2026-12-01 | Sin devolver",
                activos.get(0).toString());
        assertEquals(3, activos.get(1).getIdPrestamo());
    }

    @Test
    void prestarMarcaElLibroYApuntaElPrestamo() {
        assertTrue(dao.prestar(2, 3));

        assertFalse(libroDAO.buscarPorId(2).isDisponible());
        assertEquals(3, dao.listarActivos().size());
    }

    @Test
    void noSePuedePrestarUnLibroPrestadoOInexistente() {
        assertFalse(dao.prestar(3, 1));
        assertFalse(dao.prestar(99, 1));
        assertEquals(2, dao.listarActivos().size());
    }

    @Test
    void siElSocioNoExisteSeDeshaceTodo() {
        // El UPDATE del libro va bien, pero el INSERT falla: rollback de los dos
        assertFalse(dao.prestar(4, 99));

        assertTrue(libroDAO.buscarPorId(4).isDisponible());
        assertEquals(2, dao.listarActivos().size());
    }

    @Test
    void devolverDejaElLibroDisponible() {
        assertTrue(dao.devolver(1));

        assertTrue(libroDAO.buscarPorId(3).isDisponible());
        assertEquals(1, dao.listarActivos().size());
    }

    @Test
    void noSePuedeDevolverDosVecesNiUnPrestamoInexistente() {
        assertFalse(dao.devolver(2));
        assertFalse(dao.devolver(99));
    }
}
