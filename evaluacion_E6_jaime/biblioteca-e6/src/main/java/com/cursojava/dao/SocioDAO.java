package com.cursojava.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.modelo.Socio;

// DAO de los socios: aquí está todo el SQL de la tabla socio
public class SocioDAO {

    // INSERTAR: guarda un socio nuevo y deja su número dentro del objeto.
    // Si el email está repetido, el UNIQUE de MySQL da un error y devuelve false
    public boolean insertar(Socio socio) {
        String sql = "INSERT INTO socio (nombre, email, ciudad) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Rellenar los huecos ? en orden
            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getEmail());
            ps.setString(3, socio.getCiudad());

            if (ps.executeUpdate() != 1) {
                return false;
            }

            // Leer el número nuevo y guardarlo en el objeto
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    socio.setIdSocio(claves.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            System.out.println("[X] [SocioDAO] Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // LISTAR: todos los socios ordenados por su número (lista vacía si no hay o si falla)
    public ArrayList<Socio> listarTodos() {
        ArrayList<Socio> socios = new ArrayList<>();
        String sql = "SELECT id_socio, nombre, email, ciudad FROM socio ORDER BY id_socio";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                socios.add(mapearSocio(rs));
            }

        } catch (SQLException e) {
            System.out.println("[X] [SocioDAO] Error al listar: " + e.getMessage());
        }
        return socios;
    }

    // BUSCAR: el socio con ese número, o null si no existe
    public Socio buscarPorId(int id) {
        String sql = "SELECT id_socio, nombre, email, ciudad FROM socio WHERE id_socio = ?";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSocio(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("[X] [SocioDAO] Error al buscar: " + e.getMessage());
        }
        return null;
    }

    // AYUDANTE: convierte la fila actual del ResultSet en un objeto Socio
    private Socio mapearSocio(ResultSet rs) throws SQLException {
        return new Socio(
                rs.getInt("id_socio"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("ciudad"));
    }
}
