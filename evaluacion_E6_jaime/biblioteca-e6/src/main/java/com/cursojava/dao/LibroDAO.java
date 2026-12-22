package com.cursojava.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.modelo.Libro;

// DAO de los libros: aquí está todo el SQL de la tabla libro
public class LibroDAO {

    // INSERTAR: guarda un libro nuevo y deja su número dentro del objeto
    public boolean insertar(Libro libro) {
        String sql = "INSERT INTO libro (titulo, autor, precio, disponible) VALUES (?, ?, ?, ?)";

        // RETURN_GENERATED_KEYS: pide a MySQL el número que asigna al libro
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Rellenar los huecos ? en orden
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setDouble(3, libro.getPrecio());
            ps.setBoolean(4, libro.isDisponible());

            if (ps.executeUpdate() != 1) {
                return false;
            }

            // Leer el número nuevo y guardarlo en el objeto
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    libro.setIdLibro(claves.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // LISTAR: todos los libros ordenados por su número (lista vacía si no hay o si falla)
    public ArrayList<Libro> listarTodos() {
        ArrayList<Libro> libros = new ArrayList<>();
        String sql = "SELECT id_libro, titulo, autor, precio, disponible FROM libro ORDER BY id_libro";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            // Cada vuelta del while es una fila de la tabla
            while (rs.next()) {
                libros.add(mapearLibro(rs));
            }

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al listar: " + e.getMessage());
        }
        return libros;
    }

    // BUSCAR: el libro con ese número, o null si no existe
    public Libro buscarPorId(int id) {
        String sql = "SELECT id_libro, titulo, autor, precio, disponible FROM libro WHERE id_libro = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            // Como mucho hay una fila, porque id_libro es clave primaria
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearLibro(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al buscar: " + e.getMessage());
        }
        return null;
    }

    // BUSCAR POR TÍTULO: los libros cuyo título contiene ese texto (lista vacía si no hay o si falla)
    public ArrayList<Libro> buscarPorTitulo(String texto) {
        ArrayList<Libro> libros = new ArrayList<>();
        String sql = "SELECT id_libro, titulo, autor, precio, disponible FROM libro "
                + "WHERE titulo LIKE ? ORDER BY id_libro";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            // Los % van en el valor, no en el SQL: puede haber texto antes y después
            ps.setString(1, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    libros.add(mapearLibro(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al buscar por título: " + e.getMessage());
        }
        return libros;
    }

    // ACTUALIZAR: cambia el precio de un libro. true si ha cambiado 1 fila
    public boolean actualizarPrecio(int id, double nuevoPrecio) {
        String sql = "UPDATE libro SET precio = ? WHERE id_libro = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, nuevoPrecio);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al actualizar el precio: " + e.getMessage());
            return false;
        }
    }

    // ELIMINAR: borra un libro por su número. true si ha borrado 1 fila
    public boolean eliminar(int id) {
        String sql = "DELETE FROM libro WHERE id_libro = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("[X] [LibroDAO] Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    // AYUDANTE: convierte la fila actual del ResultSet en un objeto Libro.
    // Si falla, el error lo recoge el catch del método que lo llama
    private Libro mapearLibro(ResultSet rs) throws SQLException {
        return new Libro(
                rs.getInt("id_libro"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getDouble("precio"),
                rs.getBoolean("disponible"));
    }
}
