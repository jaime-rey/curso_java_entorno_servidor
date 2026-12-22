package com.cursojava.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests de Libro, Socio y Prestamo: constructores y formato exacto de toString()
class ModeloTest {

    @Test
    void libroNuevoEmpiezaSinNumeroYDisponible() {
        Libro libro = new Libro("Clean Code", "Robert C. Martin", 31.50);

        assertEquals(0, libro.getIdLibro());
        assertTrue(libro.isDisponible());
    }

    @Test
    void toStringDeLibroDisponibleYPrestado() {
        Libro libro = new Libro(1, "Java desde Cero", "Ana López", 24.90, true);
        assertEquals("[#1] Java desde Cero (Ana López) - 24,90 € | Disponible", libro.toString());

        libro.setDisponible(false);
        assertEquals("[#1] Java desde Cero (Ana López) - 24,90 € | Prestado", libro.toString());
    }

    @Test
    void socioNuevoYToString() {
        Socio socio = new Socio("Laura Gil", "laura@correo.es", "Sevilla");
        assertEquals(0, socio.getIdSocio());

        socio.setIdSocio(1);
        assertEquals("[#1] Laura Gil | laura@correo.es | Sevilla", socio.toString());
    }

    @Test
    void toStringDePrestamoSinDevolverYDevuelto() {
        Prestamo activo = new Prestamo(1, 3, "Servidores con Node.js", 1, "Laura Gil", "2026-12-01", null);
        assertEquals("Préstamo #1 | Servidores con Node.js -> Laura Gil | desde 2026-12-01 | Sin devolver",
                activo.toString());

        Prestamo devuelto = new Prestamo(2, 1, "Java desde Cero", 2, "Pedro Ramos", "2026-12-02", "2026-12-10");
        assertEquals("Préstamo #2 | Java desde Cero -> Pedro Ramos | desde 2026-12-02 | Devuelto el 2026-12-10",
                devuelto.toString());
    }
}
