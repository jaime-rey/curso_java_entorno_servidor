package com.cursojava;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.cursojava.model.Usuario;

public class InsertarUsuario {

    private static final String SQL_INSERT = "INSERT INTO usuario (id_usuario, nombre, email) VALUES (?, ?, ?)";

    public static int insertar(Usuario usuario) throws SQLException {
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, usuario.getIdUsuario());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getEmail());

            return ps.executeUpdate();
        }
    }
}
