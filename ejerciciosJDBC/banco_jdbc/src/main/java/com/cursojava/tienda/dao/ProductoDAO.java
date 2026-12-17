package com.cursojava.tienda.dao;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.tienda.modelo.Producto;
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

// EL «ENCARGADO DEL ALMACÉN» de la tabla producto.
// Es la ÚNICA clase que escribe SQL sobre esa tabla. Las demás clases solo le piden cosas.
// @Slf4j: Lombok nos crea un objeto "log" para escribir mensajes (info, warn, error...).
@Slf4j
public class ProductoDAO {

    // ===== 1. CREATE: guardar un producto nuevo =====
    // Recibe un objeto sin número, lo inserta y le apunta dentro el número que pone
    // MySQL
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            int filas = ps.executeUpdate();
            // Leemos el número que ha puesto MySQL y lo guardamos en el objeto
            ResultSet rsClaves = ps.getGeneratedKeys();
            if (rsClaves.next()) {
                p.setIdProducto(rsClaves.getInt(1));
            }
            return filas == 1;
        } catch (SQLException e) {
            log.error("Error al insertar producto", e);
            return false;
        }
    }

    // ===== 2. READ (todos): traer toda la tabla como una lista de objetos =====
    public List<Producto> listarTodos() {
        ArrayList<Producto> lista = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto ORDER BY id_producto";
        try (Connection con = ConexionBD.obtenerConexionTienda();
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

    // ===== 3. READ (uno): buscar un producto por su número =====
    // Devuelve el objeto, o null si no existe
    public Producto buscarPorId(int id) {
        Producto encontrado = null;
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                encontrado = mapearProducto(rs);
            }
        } catch (SQLException e) {
            log.error("Error al buscar producto con id {}", id, e);
        }
        return encontrado;
    }

    // ===== 3.b READ (varios): buscar varios productos de golpe con WHERE ... IN (?, ?, ...) =====
    // Devuelve un Map id -> Producto. Los ids que no existan simplemente no estarán.
    public Map<Integer, Producto> buscarPorIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        String placeholders = ids.stream().map(x -> "?").collect(Collectors.joining(", "));
        String sql = "SELECT id_producto, nombre, precio, stock FROM producto"
                + " WHERE id_producto IN (" + placeholders + ")";
        Map<Integer, Producto> encontrados = new HashMap<>();
        try (Connection con = ConexionBD.obtenerConexionTienda();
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

    // ===== 4. UPDATE: guardar en MySQL los datos que tiene AHORA el objeto =====
    public boolean actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, stock = ? WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getIdProducto());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al actualizar producto con id {}", p.getIdProducto(), e);
            return false;
        }
    }

    // ===== 5. DELETE: borrar un producto por su número =====
    public boolean eliminar(int id) {
        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexionTienda();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Error al eliminar producto con id {}", id, e);
            return false;
        }
    }

    // ===== EL AYUDANTE: convierte la fila actual del ResultSet en un objeto
    // Producto =====
    // private: solo lo usa el propio DAO. Así las 4 lecturas de columnas se
    // escriben UNA sola vez.
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getDouble("precio"),
                rs.getInt("stock"));
    }
}
