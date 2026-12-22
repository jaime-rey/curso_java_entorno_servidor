package com.cursojava.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.cursojava.conexion.ConexionBD;
import com.cursojava.modelo.Prestamo;

// DAO de los préstamos. Prestar y devolver cambian dos tablas,
// así que usan una transacción: o se guardan los dos cambios o ninguno
public class PrestamoDAO {

    // PRESTAR: marca el libro como prestado y apunta el préstamo con la fecha de hoy
    public boolean prestar(int idLibro, int idSocio) {
        String sqlLibro = "UPDATE libro SET disponible = FALSE WHERE id_libro = ? AND disponible = TRUE";
        String sqlPrestamo = "INSERT INTO prestamo (id_libro, id_socio, fecha_prestamo) VALUES (?, ?, CURDATE())";

        try (Connection con = ConexionBD.obtenerConexion()) {
            // Empieza la transacción: nada es definitivo hasta el commit
            con.setAutoCommit(false);

            try (PreparedStatement psLibro = con.prepareStatement(sqlLibro);
                    PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo)) {

                // Paso 1: marcar el libro como prestado, solo si está disponible
                psLibro.setInt(1, idLibro);
                if (psLibro.executeUpdate() != 1) {
                    con.rollback();
                    System.out.println("[!] El libro " + idLibro + " no existe o ya está prestado.");
                    return false;
                }

                // Paso 2: apuntar el préstamo (falla si el socio no existe, por la FOREIGN KEY)
                psPrestamo.setInt(1, idLibro);
                psPrestamo.setInt(2, idSocio);
                psPrestamo.executeUpdate();

                // Los dos pasos han ido bien: guardar los cambios
                con.commit();
                return true;

            } catch (SQLException e) {
                // Algo ha fallado: deshacer todo y pasar el error al catch de fuera
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("[X] [PrestamoDAO] Error al prestar: " + e.getMessage());
            return false;
        }
    }

    // DEVOLVER: apunta la fecha de devolución y el libro vuelve a estar disponible
    public boolean devolver(int idPrestamo) {
        String sqlPrestamo = "UPDATE prestamo SET fecha_devolucion = CURDATE() "
                + "WHERE id_prestamo = ? AND fecha_devolucion IS NULL";
        // La subconsulta averigua qué libro es el de ese préstamo
        String sqlLibro = "UPDATE libro SET disponible = TRUE "
                + "WHERE id_libro = (SELECT id_libro FROM prestamo WHERE id_prestamo = ?)";

        try (Connection con = ConexionBD.obtenerConexion()) {
            // Empieza la transacción
            con.setAutoCommit(false);

            try (PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo);
                    PreparedStatement psLibro = con.prepareStatement(sqlLibro)) {

                // Paso 1: apuntar la devolución, solo si estaba sin devolver
                psPrestamo.setInt(1, idPrestamo);
                if (psPrestamo.executeUpdate() != 1) {
                    con.rollback();
                    System.out.println("[!] El préstamo " + idPrestamo + " no existe o ya está devuelto.");
                    return false;
                }

                // Paso 2: el libro vuelve a la estantería
                psLibro.setInt(1, idPrestamo);
                psLibro.executeUpdate();

                // Los dos pasos han ido bien: guardar los cambios
                con.commit();
                return true;

            } catch (SQLException e) {
                // Algo ha fallado: deshacer todo y pasar el error al catch de fuera
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("[X] [PrestamoDAO] Error al devolver: " + e.getMessage());
            return false;
        }
    }

    // LISTAR ACTIVOS: los préstamos sin devolver (lista vacía si no hay o si falla)
    public ArrayList<Prestamo> listarActivos() {
        ArrayList<Prestamo> prestamos = new ArrayList<>();
        // JOIN de las 3 tablas: el título está en libro y el nombre, en socio
        String sql = "SELECT p.id_prestamo, p.id_libro, l.titulo, p.id_socio, s.nombre, "
                + "p.fecha_prestamo, p.fecha_devolucion "
                + "FROM prestamo p "
                + "INNER JOIN libro l ON p.id_libro = l.id_libro "
                + "INNER JOIN socio s ON p.id_socio = s.id_socio "
                + "WHERE p.fecha_devolucion IS NULL "
                + "ORDER BY p.id_prestamo";

        try (Connection con = ConexionBD.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                prestamos.add(new Prestamo(
                        rs.getInt("id_prestamo"),
                        rs.getInt("id_libro"),
                        rs.getString("titulo"),
                        rs.getInt("id_socio"),
                        rs.getString("nombre"),
                        rs.getString("fecha_prestamo"),
                        rs.getString("fecha_devolucion")));
            }

        } catch (SQLException e) {
            System.out.println("[X] [PrestamoDAO] Error al listar: " + e.getMessage());
        }
        return prestamos;
    }
}
