package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BibliotecaMenuTest extends BibliotecaTestSupport {

    @Test
    void menuRunsCrudSearchesAndLoanRules() {
        String input = String.join("\n",
                "4", "3", "Menu User", "menu@example.test",
                "5", "3", "Menu Book", "Menu Author",
                "6", "2", "3", "3", "invalid-date", "2026-12-03",
                "6", "3", "3", "3", "2026-12-04",
                "6", "4", "999", "3", "2026-12-04",
                "6", "5", "1", "999", "2026-12-05",
                "1", "2", "3",
                "10", "3", "Updated User", "updated@example.test",
                "11", "3", "Updated Book", "Updated Author",
                "7", "3",
                "12", "2", "1", "2026-12-06",
                "13", "3",
                "14",
                "15", "Updated Author",
                "8", "3",
                "9", "2",
                "3",
                "4", "4", "Temporary User", "temp@example.test",
                "7", "4",
                "5", "4", "Temporary Book", "Temporary Author",
                "8", "4",
                "7", "999",
                "8", "999",
                "9", "999",
                "10", "999", "Nobody", "none@example.test",
                "11", "999", "Missing Book", "Nobody",
                "12", "999", "1", "2026-12-07",
                "13", "999",
                "15", "Absent Author",
                "invalid-option", "99", "0") + "\n";

        String output = ejecutarMenu(input);

        assertTrue(output.contains("Usuario insertado."));
        assertTrue(output.contains("Libro insertado como disponible."));
        assertTrue(output.contains("Formato de fecha no válido"));
        assertTrue(output.contains("Préstamo registrado"));
        assertTrue(output.contains("El libro no está disponible para préstamo."));
        assertTrue(output.contains("No existe el libro con ID 999."));
        assertTrue(output.contains("No existe el usuario con ID 999."));
        assertTrue(output.contains("Updated Book (libro 3) | Ana (usuario 1)"));
        assertTrue(output.contains("No se puede borrar el usuario: tiene préstamos en el historial."));
        assertTrue(output.contains("No se puede borrar el libro: tiene préstamos en el historial."));
        assertTrue(output.contains("Devolución registrada; el préstamo se conserva en el historial."));
        assertTrue(output.contains("Usuario borrado."));
        assertTrue(output.contains("Libro borrado."));
        assertTrue(output.contains("No existe ese usuario."));
        assertTrue(output.contains("No existe ese libro."));
        assertTrue(output.contains("No existe el préstamo indicado."));
        assertTrue(output.contains("Introduce un número entero."));
        assertTrue(output.contains("Opción no válida."));
        assertTrue(output.contains("Hasta luego."));
    }

    @Test
    void menuHandlesEmptyListsAndSearchResults() throws Exception {
        prepararEsquema(false);
        String output = ejecutarMenu(String.join("\n",
                "1", "2", "3", "14", "15", "Nobody", "invalid-option", "99", "0") + "\n");

        assertTrue(output.contains("No hay usuarios."));
        assertTrue(output.contains("No se encontraron libros."));
        assertTrue(output.contains("No hay préstamos."));
        assertTrue(output.contains("No se encontraron libros."));
        assertTrue(output.contains("Opción no válida."));
    }
}
