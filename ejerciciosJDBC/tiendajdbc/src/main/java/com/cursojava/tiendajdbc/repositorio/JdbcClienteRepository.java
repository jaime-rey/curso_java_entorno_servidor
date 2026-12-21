package com.cursojava.tiendajdbc.repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.cursojava.tiendajdbc.conexion.ConexionBD;
import com.cursojava.tiendajdbc.modelo.Cliente;

import lombok.extern.slf4j.Slf4j;

// Implementación JDBC del repositorio de clientes.
@Slf4j
public class JdbcClienteRepository implements ClienteRepository {

    @Override
    public boolean insertar(Cliente c) {
        String sql = "INSERT INTO cliente (nombre, dni, email, telefono) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDni());
            ps.setString(3, c.getEmail());
            if (c.getTelefono() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, c.getTelefono());
            }
            int filas = ps.executeUpdate();
            try (ResultSet rsClaves = ps.getGeneratedKeys()) {
                if (rsClaves.next()) {
                    c.setIdCliente(rsClaves.getInt(1));
                }
            }
            return filas == 1;
        } catch (SQLException e) {
            log.error("Error al insertar cliente {}", c.getEmail(), e);
            return false;
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, dni, email, telefono FROM cliente ORDER BY id_cliente";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            log.error("Error al listar clientes", e);
        }
        return lista;
    }

    @Override
    public Cliente buscarPorId(int id) {
        Cliente encontrado = null;
        String sql = "SELECT id_cliente, nombre, dni, email, telefono FROM cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    encontrado = mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar cliente con id {}", id, e);
        }
        return encontrado;
    }

    @Override
    public Cliente buscarPorDni(String dni) {
        if (dni == null) return null;
        Cliente encontrado = null;
        String sql = "SELECT id_cliente, nombre, dni, email, telefono FROM cliente WHERE dni = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    encontrado = mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar cliente con dni {}", dni, e);
        }
        return encontrado;
    }

    // LIKE case-insensitive por la collation utf8mb4_unicode_ci. Los %, _ y \
    // del input se escapan para no actuar como comodines.
    @Override
    public List<Cliente> buscarPorNombre(String texto) {
        List<Cliente> encontrados = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre, dni, email, telefono FROM cliente"
                + " WHERE nombre LIKE ? ESCAPE '\\\\' ORDER BY nombre";
        String patron = "%" + texto
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encontrados.add(mapearCliente(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar clientes con nombre que contiene {}", texto, e);
        }
        return encontrados;
    }

    @Override
    public boolean actualizar(Cliente c) {
        String sql = "UPDATE cliente SET nombre = ?, dni = ?, email = ?, telefono = ? WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDni());
            ps.setString(3, c.getEmail());
            if (c.getTelefono() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, c.getTelefono());
            }
            ps.setInt(5, c.getIdCliente());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al actualizar cliente con id {}", c.getIdCliente(), e);
            return false;
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al eliminar cliente con id {}", id, e);
            return false;
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre"),
                rs.getString("dni"),
                rs.getString("email"),
                rs.getString("telefono"));
    }
}
