package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.junit.jupiter.api.Test;

class ConsoleEntrypointsTest extends BibliotecaTestSupport {

    @Test
    void keyboardProgramsValidateAndInsertRecords() throws Exception {
        String invalidBookId = ejecutarConConsola(
                "not-an-id\n", () -> InsertarLibroTeclado.main(new String[0]));
        assertTrue(invalidBookId.contains("El ID debe ser un número entero."));

        String insertedBook = ejecutarConConsola(
                "3\nEl señor\nAna\n", () -> InsertarLibroTeclado.main(new String[0]));
        assertTrue(insertedBook.contains("Filas insertadas: 1"));
        assertEqualsBookTitle(3, "El señor");
        String duplicateBook = ejecutarConConsola(
                "3\nDuplicado\nAna\n", () -> InsertarLibroTeclado.main(new String[0]));
        assertTrue(duplicateBook.contains("Ya existe un libro con id 3"));

        String invalidUserId = ejecutarConConsola(
                "not-an-id\n", () -> InsertarUsuarioTeclado.main(new String[0]));
        assertTrue(invalidUserId.contains("El ID debe ser un número entero."));
        String insertedUser = ejecutarConConsola(
                "3\nMarta\nmarta@example.test\n", () -> InsertarUsuarioTeclado.main(new String[0]));
        assertTrue(insertedUser.contains("Filas insertadas: 1"));
        String duplicateUser = ejecutarConConsola(
                "3\nDuplicada\nduplicate@example.test\n", () -> InsertarUsuarioTeclado.main(new String[0]));
        assertTrue(duplicateUser.contains("Ya existe un usuario con id 3"));
    }

    @Test
    void sampleProgramsExerciseTheirDatabasePaths() throws Exception {
        String firstInsert = ejecutarConConsola("", () -> InsertarLibro.main(new String[0]));
        assertTrue(firstInsert.contains("Filas insertadas: 1"));
        String duplicateInsert = ejecutarConConsola("", () -> InsertarLibro.main(new String[0]));
        assertTrue(duplicateInsert.contains("Ya existe un libro con id 100"));

        String connectionOutput = ejecutarConConsola("", () -> ConexionBasica.main(new String[0]));
        assertTrue(connectionOutput.contains("Conexión exitosa"));
        assertTrue(connectionOutput.contains("Java básico"));
    }

    private void assertEqualsBookTitle(int id, String expected) throws Exception {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:h2:mem:bibliotecaTest;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT titulo FROM libro WHERE id_libro = ?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                assertTrue(expected.equals(resultSet.getString(1)));
            }
        }
    }
}
