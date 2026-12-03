package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cursojava.dao.LibroDAO;
import com.cursojava.dao.PrestamoDAO;
import com.cursojava.dao.UsuarioDAO;
import com.cursojava.exception.EntidadNoEncontradaException;
import com.cursojava.model.Libro;
import com.cursojava.model.Prestamo;
import com.cursojava.model.Usuario;

class BibliotecaDaoTest extends BibliotecaTestSupport {

    @Test
    void userAndBookDaosSupportCrudAndSearch() throws SQLException {
        assertEquals(2, UsuarioDAO.listar().size());
        assertTrue(UsuarioDAO.buscarPorId(1).isPresent());
        assertFalse(UsuarioDAO.buscarPorId(999).isPresent());
        assertEquals(1, UsuarioDAO.insertar(new Usuario(3, "Marta", "marta@example.test")));
        assertEquals(1, UsuarioDAO.actualizar(new Usuario(3, "Marta Actualizada", "marta2@example.test")));
        assertEquals(0, UsuarioDAO.actualizar(new Usuario(999, "Nadie", "nadie@example.test")));
        assertEquals("Marta Actualizada", UsuarioDAO.buscarPorId(3).orElseThrow().getNombre());
        assertEquals(1, UsuarioDAO.eliminar(3));
        assertEquals(0, UsuarioDAO.eliminar(999));
        assertThrows(SQLException.class, () -> UsuarioDAO.eliminar(2));

        assertEquals(2, LibroDAO.listar().size());
        assertEquals(1, LibroDAO.listarDisponibles().size());
        assertEquals("Java básico", LibroDAO.listarDisponibles().get(0).getTitulo());
        assertEquals(1, LibroDAO.buscarPorAutor("Ana").size());
        assertTrue(LibroDAO.buscarPorAutor("Sin resultados").isEmpty());
        assertEquals(1, LibroDAO.insertar(new Libro(3, "Nuevo libro", "Nueva autora", true)));
        assertEquals(1, LibroDAO.actualizar(new Libro(3, "Título cambiado", "Autora cambiada", false)));
        assertEquals("Título cambiado", LibroDAO.listar().stream()
                .filter(libro -> libro.getIdLibro() == 3)
                .findFirst().orElseThrow().getTitulo());
        assertEquals(1, LibroDAO.eliminar(3));
        assertEquals(0, LibroDAO.eliminar(999));
        assertThrows(SQLException.class, () -> LibroDAO.eliminar(2));
    }

    @Test
    void loansValidateReferencesAvailabilityAndPreserveReturnHistory() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 12, 3);
        assertThrows(EntidadNoEncontradaException.class,
                () -> PrestamoDAO.insertar(new Prestamo(2, 1, 999, fecha, null)));
        assertThrows(EntidadNoEncontradaException.class,
                () -> PrestamoDAO.insertar(new Prestamo(2, 999, 1, fecha, null)));
        assertThrows(SQLException.class,
                () -> PrestamoDAO.insertar(new Prestamo(2, 2, 1, fecha, null)));

        assertThrows(SQLException.class,
                () -> PrestamoDAO.insertar(new Prestamo(1, 1, 1, fecha, null)));
        assertTrue(libroDisponible(1), "A failed insert must roll back book availability.");

        try (Connection connection = DriverManager.getConnection(
                "jdbc:h2:mem:bibliotecaTest;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO libro VALUES (3, 'Estado incoherente', 'Test', TRUE)");
            statement.execute("INSERT INTO prestamo "
                    + "(id_prestamo, id_libro, id_usuario, fecha_prestamo, fecha_devolucion) "
                    + "VALUES (4, 3, 1, DATE '2026-12-01', NULL)");
        }
        assertThrows(SQLException.class,
                () -> PrestamoDAO.insertar(new Prestamo(5, 3, 1, fecha, null)));

        assertEquals(1, PrestamoDAO.insertar(new Prestamo(2, 1, 1, fecha, null)));
        assertFalse(libroDisponible(1));
        assertThrows(SQLException.class,
                () -> PrestamoDAO.insertar(new Prestamo(3, 1, 1, fecha, null)));

        List<Prestamo> prestamos = PrestamoDAO.listar();
        Prestamo inserted = prestamos.stream()
                .filter(prestamo -> prestamo.getIdPrestamo() == 2)
                .findFirst().orElseThrow();
        assertEquals("Java básico", inserted.getTituloLibro());
        assertEquals("Ana", inserted.getNombreUsuario());

        LocalDate fechaModificada = LocalDate.of(2026, 12, 4);
        assertEquals(1, PrestamoDAO.actualizar(2, 2, fechaModificada));
        assertEquals(0, PrestamoDAO.actualizar(999, 2, fechaModificada));
        assertEquals(1, PrestamoDAO.devolver(2));
        assertTrue(libroDisponible(1));

        Prestamo devuelto = PrestamoDAO.listar().stream()
                .filter(prestamo -> prestamo.getIdPrestamo() == 2)
                .findFirst().orElseThrow();
        assertNotNull(devuelto.getFechaDevolucion());
        assertEquals(2, devuelto.getIdUsuario());
        assertEquals(fechaModificada, devuelto.getFechaPrestamo());
        assertThrows(SQLException.class, () -> PrestamoDAO.devolver(2));
        assertThrows(SQLException.class, () -> PrestamoDAO.devolver(999));
    }
}
