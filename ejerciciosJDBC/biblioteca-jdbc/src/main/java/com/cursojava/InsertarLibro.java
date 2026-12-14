package com.cursojava;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import com.cursojava.model.Libro;

public class InsertarLibro {

    // Los ? son huecos que rellena el PreparedStatement: nunca se concatenan
    // valores dentro de la SQL (evita inyección SQL y problemas con comillas)
    private static final String SQL_INSERT =
            "INSERT INTO libro (id_libro, titulo, autor, disponible) VALUES (?, ?, ?, ?)";

    /**
     * Inserta un libro en la base de datos.
     *
     * @return el número de filas insertadas (1 si ha ido bien)
     * @throws SQLException si falla la conexión o la inserción
     */
    public static int insertar(Libro libro) throws SQLException {
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, libro.getIdLibro());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setBoolean(4, libro.isDisponible());

            return ps.executeUpdate();
        }
    }

    public static void main(String[] args) {
        Libro nuevo = new Libro(100, "El nombre del viento", "Patrick Rothfuss", true);

        try {
            int filas = insertar(nuevo);
            System.out.println("Filas insertadas: " + filas);
        } catch (SQLIntegrityConstraintViolationException e) {
            // Salta si ya existe un libro con ese id_libro (clave primaria duplicada)
            System.out.println("Ya existe un libro con id " + nuevo.getIdLibro());
        } catch (SQLException e) {
            System.out.println("Error al insertar el libro: " + e.getMessage());
        }
    }
}
