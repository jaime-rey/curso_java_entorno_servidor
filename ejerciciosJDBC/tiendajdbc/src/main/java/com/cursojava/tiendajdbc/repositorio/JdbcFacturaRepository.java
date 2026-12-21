package com.cursojava.tiendajdbc.repositorio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import com.cursojava.tiendajdbc.conexion.ConexionBD;
import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.LineaFactura;

import lombok.extern.slf4j.Slf4j;

// Implementación JDBC del repositorio de facturas. Lo interesante aquí es
// crearFactura: tres SQL distintos (INSERT cabecera, INSERT línea, UPDATE
// stock), todos envueltos en UNA transacción. Si algo falla, rollback.
@Slf4j
public class JdbcFacturaRepository implements FacturaRepository {

    // Zona horaria del negocio: una factura emitida a las 00:30 en Madrid
    // tiene que llevar la fecha del "hoy" español, no la del servidor.
    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    @Override
    public boolean crearFactura(Factura factura) {
        String sqlCabecera =
                "INSERT INTO factura (id_cliente, fecha, total) VALUES (?, ?, ?)";
        String sqlLinea =
                "INSERT INTO linea_factura "
              + "(id_factura, id_producto, cantidad, precio_unitario, tipo_iva) "
              + "VALUES (?, ?, ?, ?, ?)";
        // El truco del stock: solo descuenta si hay bastante. Si no, el WHERE
        // no encuentra la fila, executeUpdate() devuelve 0 y hacemos rollback.
        String sqlStock =
                "UPDATE producto SET stock = stock - ? "
              + "WHERE id_producto = ? AND stock >= ?";

        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            // Nada se guarda hasta que hagamos commit explícito.
            con.setAutoCommit(false);

            LocalDate fecha = LocalDate.now(ZONA);
            BigDecimal total = factura.calcularTotal();

            try (PreparedStatement psCab = con.prepareStatement(
                    sqlCabecera, Statement.RETURN_GENERATED_KEYS)) {
                psCab.setInt(1, factura.getIdCliente());
                psCab.setDate(2, Date.valueOf(fecha));
                psCab.setBigDecimal(3, total);
                psCab.executeUpdate();
                try (ResultSet rs = psCab.getGeneratedKeys()) {
                    if (rs.next()) {
                        factura.setIdFactura(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement psLin = con.prepareStatement(sqlLinea);
                 PreparedStatement psStk = con.prepareStatement(sqlStock)) {
                for (LineaFactura linea : factura.getLineas()) {
                    psLin.setInt(1, factura.getIdFactura());
                    psLin.setInt(2, linea.getIdProducto());
                    psLin.setInt(3, linea.getCantidad());
                    psLin.setBigDecimal(4, linea.getPrecioUnitario());
                    psLin.setBigDecimal(5, linea.getTipoIva());
                    psLin.executeUpdate();

                    psStk.setInt(1, linea.getCantidad());
                    psStk.setInt(2, linea.getIdProducto());
                    psStk.setInt(3, linea.getCantidad());
                    if (psStk.executeUpdate() != 1) {
                        log.warn("[!] Sin stock para el producto {}: rollback",
                                linea.getIdProducto());
                        con.rollback();
                        return false;
                    }
                }
            }

            con.commit();
            factura.setFecha(fecha);
            factura.setTotal(total);
            return true;
        } catch (SQLException e) {
            log.error("Error al crear factura", e);
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) {
                    log.error("Error al hacer rollback", ex);
                }
            }
            return false;
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException ex) {
                    log.error("Error al cerrar conexión", ex);
                }
            }
        }
    }

    @Override
    public Factura buscarPorId(int idFactura) {
        // Dos consultas distintas: cabecera (con nombre del cliente) y líneas
        // (con nombre del producto). Un solo SELECT con JOIN también funciona,
        // pero dejaría la cabecera repetida en cada fila.
        String sqlCabecera =
                "SELECT f.id_factura, f.id_cliente, c.nombre AS nombre_cliente, "
              + "       c.dni AS dni_cliente, f.fecha, f.total "
              + "FROM factura f "
              + "JOIN cliente c ON c.id_cliente = f.id_cliente "
              + "WHERE f.id_factura = ?";
        String sqlLineas =
                "SELECT l.id_linea, l.id_producto, p.nombre AS nombre_producto, "
              + "       l.cantidad, l.precio_unitario, l.tipo_iva "
              + "FROM linea_factura l "
              + "JOIN producto p ON p.id_producto = l.id_producto "
              + "WHERE l.id_factura = ? "
              + "ORDER BY l.id_linea";
        Factura encontrada = null;
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement psCab = con.prepareStatement(sqlCabecera);
             PreparedStatement psLin = con.prepareStatement(sqlLineas)) {
            psCab.setInt(1, idFactura);
            try (ResultSet rs = psCab.executeQuery()) {
                if (rs.next()) {
                    encontrada = mapearFactura(rs);
                }
            }
            if (encontrada != null) {
                psLin.setInt(1, idFactura);
                try (ResultSet rs = psLin.executeQuery()) {
                    while (rs.next()) {
                        encontrada.agregarLinea(mapearLinea(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Error al buscar factura {}", idFactura, e);
        }
        return encontrada;
    }

    @Override
    public List<Factura> listarTodas() {
        String sql =
                "SELECT f.id_factura, f.id_cliente, c.nombre AS nombre_cliente, "
              + "       c.dni AS dni_cliente, f.fecha, f.total "
              + "FROM factura f "
              + "JOIN cliente c ON c.id_cliente = f.id_cliente "
              + "ORDER BY f.id_factura";
        List<Factura> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFactura(rs));
            }
        } catch (SQLException e) {
            log.error("Error al listar facturas", e);
        }
        return lista;
    }

    @Override
    public List<Factura> listarPorCliente(int idCliente) {
        String sql =
                "SELECT f.id_factura, f.id_cliente, c.nombre AS nombre_cliente, "
              + "       c.dni AS dni_cliente, f.fecha, f.total "
              + "FROM factura f "
              + "JOIN cliente c ON c.id_cliente = f.id_cliente "
              + "WHERE f.id_cliente = ? "
              + "ORDER BY f.id_factura";
        List<Factura> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFactura(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Error al listar facturas del cliente {}", idCliente, e);
        }
        return lista;
    }

    @Override
    public BigDecimal totalFacturado() {
        // COALESCE para que SUM devuelva 0 en vez de NULL cuando no hay facturas.
        String sql = "SELECT COALESCE(SUM(total), 0) AS suma FROM factura";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal("suma");
            }
        } catch (SQLException e) {
            log.error("Error al calcular total facturado", e);
        }
        return BigDecimal.ZERO;
    }

    private Factura mapearFactura(ResultSet rs) throws SQLException {
        return new Factura(
                rs.getInt("id_factura"),
                rs.getInt("id_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("dni_cliente"),
                rs.getDate("fecha").toLocalDate(),
                rs.getBigDecimal("total"));
    }

    private LineaFactura mapearLinea(ResultSet rs) throws SQLException {
        return new LineaFactura(
                rs.getInt("id_linea"),
                rs.getInt("id_producto"),
                rs.getString("nombre_producto"),
                rs.getInt("cantidad"),
                rs.getBigDecimal("precio_unitario"),
                rs.getBigDecimal("tipo_iva"));
    }
}
