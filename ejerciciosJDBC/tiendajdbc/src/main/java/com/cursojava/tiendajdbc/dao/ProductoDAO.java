package com.cursojava.tiendajdbc.dao;

import com.cursojava.tiendajdbc.conexion.ConexionBD;
import com.cursojava.tiendajdbc.modelo.Producto;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// EL «ENCARGADO DEL ALMACÉN» de la tabla producto: la ÚNICA clase que escribe SQL sobre esa tabla.
// Los precios viajan como BigDecimal en ambos sentidos (setBigDecimal/getBigDecimal), que es lo
// que se corresponde con la columna DECIMAL(10, 2) en MySQL.
@Slf4j
public class ProductoDAO {

    // ===== 1. CREATE: guardar un producto nuevo =====
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            int filas = ps.executeUpdate();
            try (ResultSet rsClaves = ps.getGeneratedKeys()) {
                if (rsClaves.next()) {
                    p.setIdProducto(rsClaves.getInt(1));
                }
            }
            return filas == 1;
        } catch (SQLException e) {
            log.error("Error al insertar producto", e);
            return false;
        }
    }

    // ===== 2. READ (todos) =====
    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto ORDER BY id_producto";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            log.error("Error al listar productos", e);
        }
        return lista;
    }

    // ===== 3. READ (uno por id) =====
    public Producto buscarPorId(int id) {
        Producto encontrado = null;
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    encontrado = mapearProducto(rs);
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar producto con id {}", id, e);
        }
        return encontrado;
    }

    // ===== 3.b READ (varios por ids) con WHERE ... IN (?, ?, ...) =====
    // Devuelve un Map id -> Producto. Los ids que no existan simplemente no
    // estarán.
    public Map<Integer, Producto> buscarPorIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        String placeholders = ids.stream().map(x -> "?").collect(Collectors.joining(", "));
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto"
                + " WHERE id_producto IN (" + placeholders + ")";
        Map<Integer, Producto> encontrados = new HashMap<>();
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            for (Integer id : ids) {
                ps.setInt(i++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = mapearProducto(rs);
                    encontrados.put(p.getIdProducto(), p);
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar productos por ids {}", ids, e);
        }
        return encontrados;
    }

    // ===== 4. UPDATE =====
    public boolean actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, stock = ? WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getIdProducto());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al actualizar producto con id {}", p.getIdProducto(), e);
            return false;
        }
    }

    // ===== 5. DELETE =====
    public boolean eliminar(int id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al eliminar producto con id {}", id, e);
            return false;
        }
    }

    // Busca productos cuyo nombre contenga el texto (case-insensitive por la
    // collation utf8mb4_unicode_ci). Los % y _ del texto se escapan para que no
    // actúen como comodines: buscar "50%" significa "50%", no "cualquier cosa".
    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> encontrados = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto"
                + " WHERE nombre LIKE ? ESCAPE '\\\\'";
        String patron = "%" + nombre
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encontrados.add(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar productos con nombre que contiene {}", nombre, e);
        }
        return encontrados;
    }

    // ===== EJERCICIO: productos con stock por debajo de un umbral =====
    public List<Producto> listarConStockBajo(int umbral) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto"
                + " WHERE stock < ? ORDER BY stock, id_producto";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, umbral);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Error al listar productos con stock bajo {}", umbral, e);
        }
        return lista;
    }

    // ===== EJERCICIO: actualizar SOLO el stock (más barato que un UPDATE completo) =====
    public boolean actualizarStock(int id, int nuevoStock) {
        String sql = "UPDATE producto SET stock = ? WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al actualizar stock del producto {}", id, e);
            return false;
        }
    }

    // ===== EJERCICIO: contar productos sin traérselos todos =====
    public int contarTotalProductos() {
        String sql = "SELECT COUNT(*) FROM producto";
        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            log.error("Error al contar productos", e);
        }
        return 0;
    }

    // AYUDANTE: convierte la fila actual del ResultSet en un Producto.
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getBigDecimal("precio"),
                rs.getInt("stock"));
    }
}
