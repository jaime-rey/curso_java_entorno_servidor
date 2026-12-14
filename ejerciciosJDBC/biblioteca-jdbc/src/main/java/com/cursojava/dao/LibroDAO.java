package com.cursojava.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.cursojava.ConexionBasica;
import com.cursojava.InsertarLibro;
import com.cursojava.model.Libro;

public class LibroDAO {

    public static List<Libro> listar() throws SQLException {
        String sql = "SELECT id_libro, titulo, autor, disponible FROM libro ORDER BY id_libro";
        return consultar(sql, null);
    }

    public static List<Libro> listarDisponibles() throws SQLException {
        String sql = "SELECT id_libro, titulo, autor, disponible FROM libro WHERE disponible = TRUE ORDER BY id_libro";
        return consultar(sql, null);
    }

    public static List<Libro> buscarPorAutor(String autor) throws SQLException {
        String sql = "SELECT id_libro, titulo, autor, disponible FROM libro WHERE autor LIKE ? ORDER BY titulo";
        return consultar(sql, "%" + autor + "%");
    }

    private static List<Libro> consultar(String sql, String autor) throws SQLException {
        List<Libro> libros = new ArrayList<>();
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            if (autor != null) {
                ps.setString(1, autor);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    libros.add(new Libro(
                            rs.getInt("id_libro"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getBoolean("disponible")));
                }
            }
        }
        return libros;
    }

    public static int insertar(Libro libro) throws SQLException {
        return InsertarLibro.insertar(libro);
    }

    public static int actualizar(Libro libro) throws SQLException {
        String sql = "UPDATE libro SET titulo = ?, autor = ? WHERE id_libro = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setInt(3, libro.getIdLibro());
            return ps.executeUpdate();
        }
    }

    public static int eliminar(int idLibro) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM prestamo WHERE id_libro = ?";
        String deleteSql = "DELETE FROM libro WHERE id_libro = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setInt(1, idLibro);
            try (ResultSet rs = check.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new SQLException("No se puede borrar el libro: tiene préstamos en el historial.");
                }
            }
            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setInt(1, idLibro);
                return delete.executeUpdate();
            }
        }
    }
}
