package com.cursojava.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.cursojava.ConexionBasica;
import com.cursojava.exception.EntidadNoEncontradaException;
import com.cursojava.model.Prestamo;

public class PrestamoDAO {

    public static List<Prestamo> listar() throws SQLException {
        String sql = "SELECT p.id_prestamo, p.id_libro, p.id_usuario, p.fecha_prestamo, p.fecha_devolucion, "
                + "l.titulo AS titulo_libro, u.nombre AS nombre_usuario "
                + "FROM prestamo p "
                + "INNER JOIN libro l ON p.id_libro = l.id_libro "
                + "INNER JOIN usuario u ON p.id_usuario = u.id_usuario "
                + "ORDER BY p.id_prestamo";
        List<Prestamo> prestamos = new ArrayList<>();

        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date fechaDevolucion = rs.getDate("fecha_devolucion");
                prestamos.add(new Prestamo(
                        rs.getInt("id_prestamo"),
                        rs.getInt("id_libro"),
                        rs.getInt("id_usuario"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        fechaDevolucion == null ? null : fechaDevolucion.toLocalDate(),
                        rs.getString("titulo_libro"),
                        rs.getString("nombre_usuario")));
            }
        }
        return prestamos;
    }

    public static int insertar(Prestamo prestamo) throws SQLException, EntidadNoEncontradaException {
        String userSql = "SELECT id_usuario FROM usuario WHERE id_usuario = ? FOR UPDATE";
        String availabilitySql = "SELECT disponible FROM libro WHERE id_libro = ? FOR UPDATE";
        String activeLoanSql = "SELECT COUNT(*) FROM prestamo WHERE id_libro = ? AND fecha_devolucion IS NULL";
        String insertSql = "INSERT INTO prestamo "
                + "(id_prestamo, id_libro, id_usuario, fecha_prestamo, fecha_devolucion) "
                + "VALUES (?, ?, ?, ?, NULL)";
        String updateBookSql = "UPDATE libro SET disponible = FALSE WHERE id_libro = ?";

        try (Connection connection = ConexionBasica.getConnectionBiblioteca()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement ps = connection.prepareStatement(userSql)) {
                    ps.setInt(1, prestamo.getIdUsuario());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new EntidadNoEncontradaException("el usuario", prestamo.getIdUsuario());
                        }
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(availabilitySql)) {
                    ps.setInt(1, prestamo.getIdLibro());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new EntidadNoEncontradaException("el libro", prestamo.getIdLibro());
                        }
                        if (!rs.getBoolean("disponible")) {
                            throw new SQLException("El libro no está disponible para préstamo.");
                        }
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(activeLoanSql)) {
                    ps.setInt(1, prestamo.getIdLibro());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new SQLException("El libro ya tiene un préstamo activo.");
                        }
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                    ps.setInt(1, prestamo.getIdPrestamo());
                    ps.setInt(2, prestamo.getIdLibro());
                    ps.setInt(3, prestamo.getIdUsuario());
                    ps.setDate(4, Date.valueOf(prestamo.getFechaPrestamo()));
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = connection.prepareStatement(updateBookSql)) {
                    ps.setInt(1, prestamo.getIdLibro());
                    ps.executeUpdate();
                }

                connection.commit();
                return 1;
            } catch (SQLException e) {
                rollback(connection, e);
                throw e;
            } catch (EntidadNoEncontradaException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public static int devolver(int idPrestamo) throws SQLException {
        String findBookSql = "SELECT id_libro FROM prestamo WHERE id_prestamo = ?";
        String lockBookSql = "SELECT id_libro FROM libro WHERE id_libro = ? FOR UPDATE";
        String lockLoanSql = "SELECT fecha_devolucion FROM prestamo WHERE id_prestamo = ? FOR UPDATE";
        String returnSql = "UPDATE prestamo SET fecha_devolucion = CURRENT_DATE WHERE id_prestamo = ?";
        String activeLoanSql = "SELECT COUNT(*) FROM prestamo "
                + "WHERE id_libro = ? AND fecha_devolucion IS NULL AND id_prestamo <> ?";
        String updateBookSql = "UPDATE libro SET disponible = ? WHERE id_libro = ?";

        try (Connection connection = ConexionBasica.getConnectionBiblioteca()) {
            connection.setAutoCommit(false);
            try {
                int idLibro;
                try (PreparedStatement ps = connection.prepareStatement(findBookSql)) {
                    ps.setInt(1, idPrestamo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el préstamo indicado.");
                        }
                        idLibro = rs.getInt("id_libro");
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(lockBookSql)) {
                    ps.setInt(1, idLibro);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el libro asociado al préstamo.");
                        }
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(lockLoanSql)) {
                    ps.setInt(1, idPrestamo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No existe el préstamo indicado.");
                        }
                        if (rs.getDate("fecha_devolucion") != null) {
                            throw new SQLException("Ese préstamo ya consta como devuelto.");
                        }
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(returnSql)) {
                    ps.setInt(1, idPrestamo);
                    ps.executeUpdate();
                }

                boolean quedanPrestamosActivos;
                try (PreparedStatement ps = connection.prepareStatement(activeLoanSql)) {
                    ps.setInt(1, idLibro);
                    ps.setInt(2, idPrestamo);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        quedanPrestamosActivos = rs.getInt(1) > 0;
                    }
                }

                try (PreparedStatement ps = connection.prepareStatement(updateBookSql)) {
                    ps.setBoolean(1, !quedanPrestamosActivos);
                    ps.setInt(2, idLibro);
                    ps.executeUpdate();
                }

                connection.commit();
                return 1;
            } catch (SQLException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public static int actualizar(int idPrestamo, int idUsuario, LocalDate fechaPrestamo) throws SQLException {
        String sql = "UPDATE prestamo SET id_usuario = ?, fecha_prestamo = ? WHERE id_prestamo = ?";
        try (Connection connection = ConexionBasica.getConnectionBiblioteca();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(fechaPrestamo));
            ps.setInt(3, idPrestamo);
            return ps.executeUpdate();
        }
    }

    private static void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
