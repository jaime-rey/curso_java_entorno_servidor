package com.cursojava;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeEach;

abstract class BibliotecaTestSupport {

    private static final String TEST_URL = "jdbc:h2:mem:bibliotecaTest;MODE=MySQL;DB_CLOSE_DELAY=-1";

    // Los DAO de la biblioteca usan la misma base H2 que el esquema de prueba
    static {
        ConexionBasica.usarBaseDeDatosDePrueba(TEST_URL, "sa", "");
    }

    @BeforeEach
    void prepararEsquema() throws SQLException {
        prepararEsquema(true);
    }

    protected void prepararEsquema(boolean conDatos) throws SQLException {
        try (Connection connection = DriverManager.getConnection(TEST_URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.execute("DROP ALL OBJECTS");
            statement.execute("CREATE TABLE libro ("
                    + "id_libro INT PRIMARY KEY, "
                    + "titulo VARCHAR(100) NOT NULL, "
                    + "autor VARCHAR(80) NOT NULL, "
                    + "disponible BOOLEAN NOT NULL DEFAULT TRUE)");
            statement.execute("CREATE TABLE usuario ("
                    + "id_usuario INT PRIMARY KEY, "
                    + "nombre VARCHAR(80) NOT NULL, "
                    + "email VARCHAR(100) NOT NULL)");
            statement.execute("CREATE TABLE prestamo ("
                    + "id_prestamo INT PRIMARY KEY, "
                    + "id_libro INT NOT NULL, "
                    + "id_usuario INT NOT NULL, "
                    + "fecha_prestamo DATE NOT NULL, "
                    + "fecha_devolucion DATE NULL, "
                    + "FOREIGN KEY (id_libro) REFERENCES libro(id_libro), "
                    + "FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario))");

            if (conDatos) {
                statement.execute("INSERT INTO usuario VALUES "
                        + "(1, 'Ana', 'ana@example.test'), "
                        + "(2, 'Luis', 'luis@example.test')");
                statement.execute("INSERT INTO libro VALUES "
                        + "(1, 'Java básico', 'Ana Autora', TRUE), "
                        + "(2, 'SQL práctico', 'Luis Autor', FALSE)");
                statement.execute("INSERT INTO prestamo "
                        + "(id_prestamo, id_libro, id_usuario, fecha_prestamo, fecha_devolucion) "
                        + "VALUES (1, 2, 2, DATE '2026-12-01', NULL)");
            }
        }
    }

    protected String ejecutarConConsola(String entrada, Runnable accion) {
        InputStream entradaAnterior = System.in;
        PrintStream salidaAnterior = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
            accion.run();
        } finally {
            System.setIn(entradaAnterior);
            System.setOut(salidaAnterior);
        }
        return salida.toString(StandardCharsets.UTF_8);
    }

    protected String ejecutarMenu(String entrada) {
        return ejecutarConConsola(entrada, () -> BibliotecaMenu.main(new String[0]));
    }

    protected boolean libroDisponible(int idLibro) throws SQLException {
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                var statement = connection.prepareStatement(
                        "SELECT disponible FROM libro WHERE id_libro = ?")) {
            statement.setInt(1, idLibro);
            try (var resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("No existe el libro de prueba.");
                }
                return resultSet.getBoolean(1);
            }
        }
    }
}
