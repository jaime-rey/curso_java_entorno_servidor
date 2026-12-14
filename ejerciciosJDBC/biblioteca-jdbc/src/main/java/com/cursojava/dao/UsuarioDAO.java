package com.cursojava.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.cursojava.ConexionBasica;
import com.cursojava.InsertarUsuario;
import com.cursojava.model.Usuario;

public class UsuarioDAO {

    public static List<Usuario> listar() throws SQLException {
        String sql = "SELECT id_usuario, nombre, email FROM usuario ORDER BY id_usuario";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(new Usuario(rs.getInt("id_usuario"), rs.getString("nombre"), rs.getString("email")));
            }
        }
        return usuarios;
    }

    public static Optional<Usuario> buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT id_usuario, nombre, email FROM usuario WHERE id_usuario = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional
                            .of(new Usuario(rs.getInt("id_usuario"), rs.getString("nombre"), rs.getString("email")));
                }
            }
        }
        return Optional.empty();
    }

    public static int insertar(Usuario usuario) throws SQLException {
        return InsertarUsuario.insertar(usuario);
    }

    public static int actualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuario SET nombre = ?, email = ? WHERE id_usuario = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getEmail());
            ps.setInt(3, usuario.getIdUsuario());
            return ps.executeUpdate();
        }
    }

    public static int eliminar(int idUsuario) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM prestamo WHERE id_usuario = ?";
        String deleteSql = "DELETE FROM usuario WHERE id_usuario = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement check = connection.prepareStatement(checkSql)) {
            check.setInt(1, idUsuario);
            try (ResultSet rs = check.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new SQLException("No se puede borrar el usuario: tiene préstamos en el historial.");
                }
            }
            try (PreparedStatement delete = connection.prepareStatement(deleteSql)) {
                delete.setInt(1, idUsuario);
                return delete.executeUpdate();
            }
        }
    }
}
