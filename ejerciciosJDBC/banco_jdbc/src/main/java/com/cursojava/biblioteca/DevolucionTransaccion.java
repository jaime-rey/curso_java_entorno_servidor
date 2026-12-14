package com.cursojava.biblioteca;

import com.cursojava.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class DevolucionTransaccion {

    public static void main() {
        int idPrestamo;

        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Número de préstamo a devolver: ");
            idPrestamo = teclado.nextInt();
        }

        String sqlBuscar = "SELECT id_libro FROM prestamo WHERE id_prestamo = ?";
        String sqlBorrar = "DELETE FROM prestamo WHERE id_prestamo = ?";
        String sqlLiberar = "UPDATE libro SET disponible = TRUE WHERE id_libro = ?";

        try (Connection con = ConexionBD.obtenerConexionBiblioteca();
                PreparedStatement psBuscar = con.prepareStatement(sqlBuscar);
                PreparedStatement psBorrar = con.prepareStatement(sqlBorrar);
                PreparedStatement psLiberar = con.prepareStatement(sqlLiberar)) {

            // 1. EMPEZAR
            con.setAutoCommit(false);

            // 2. BUSCAR qué libro es
            psBuscar.setInt(1, idPrestamo);
            int idLibro = -1;
            try (ResultSet rs = psBuscar.executeQuery()) {
                if (rs.next()) {
                    idLibro = rs.getInt("id_libro");
                }
            }

            if (idLibro == -1) {
                // No existe el préstamo: DESHACEMOS y avisamos
                con.rollback();
                System.out.println("[!] No existe el préstamo " + idPrestamo + ". ROLLBACK: no ha cambiado nada.");
            } else {
                // 3. LOS PASOS: borrar el préstamo y dejar el libro disponible
                psBorrar.setInt(1, idPrestamo);
                psBorrar.executeUpdate();

                psLiberar.setInt(1, idLibro);
                psLiberar.executeUpdate();

                // 4. GUARDAR
                con.commit();
                System.out.println("[OK] Préstamo " + idPrestamo + " devuelto. El libro " + idLibro
                        + " vuelve a estar disponible.");
            }
        } catch (SQLException e) {
            System.out.println("[X] No se pudo devolver. No se ha guardado nada: " + e.getMessage());
        }
    }
}
