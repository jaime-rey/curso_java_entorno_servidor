// El paquete (la carpeta) donde está esta clase
package com.cursojava.biblioteca;

import com.cursojava.conexion.ConexionBD;

// La conexión: con ella controlamos commit() y rollback()
import java.sql.Connection;
// Las dos sentencias con huecos ?
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;
// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class PrestamoTransaccionBiblioteca {

    public static void main() {
        int idPrestamo;
        int idSocio;
        int idLibro;

        // Los datos del préstamo los escribe el usuario
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Número de préstamo: ");
            idPrestamo = teclado.nextInt();
            System.out.print("Número de socio: ");
            idSocio = teclado.nextInt();
            System.out.print("Número de libro: ");
            idLibro = teclado.nextInt();
        }

        // Paso 1: el libro deja de estar disponible
        String sqlOcupar = "UPDATE libro SET disponible = FALSE WHERE id_libro = ?";
        // Paso 2: apuntamos el préstamo con la fecha de hoy (CURDATE())
        String sqlPrestar = "INSERT INTO prestamo "
                + "(id_prestamo, id_libro, id_usuario, fecha_prestamo) "
                + "VALUES (?, ?, ?, CURDATE())";

        try (Connection con = ConexionBD.obtenerConexionBiblioteca();
                PreparedStatement psOcupar = con.prepareStatement(sqlOcupar);
                PreparedStatement psPrestar = con.prepareStatement(sqlPrestar)) {

            // 1. EMPEZAR
            con.setAutoCommit(false);

            // 2. LOS PASOS
            psOcupar.setInt(1, idLibro);
            psOcupar.executeUpdate();

            psPrestar.setInt(1, idPrestamo);
            psPrestar.setInt(2, idLibro);
            psPrestar.setInt(3, idSocio);
            psPrestar.executeUpdate();

            // 3. GUARDAR
            con.commit();
            System.out.println("[OK] Préstamo " + idPrestamo + " guardado con COMMIT.");
        } catch (SQLException e) {
            // 4. SI HAY UN ERROR: no se guarda nada
            System.out.println("[X] No se pudo prestar. No se ha guardado nada: " + e.getMessage());
        }
    }
}
