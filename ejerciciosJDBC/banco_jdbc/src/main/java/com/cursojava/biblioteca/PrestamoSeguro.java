// El paquete (la carpeta) donde está esta clase
package com.cursojava.biblioteca;

import com.cursojava.conexion.ConexionBD;

// La conexión: con ella controlamos commit() y rollback()
import java.sql.Connection;
// Las dos sentencias con huecos ?
import java.sql.PreparedStatement;
// El error que da JDBC si algo falla
import java.sql.SQLException;

public class PrestamoSeguro {

    public static void main() {
        // Los datos del préstamo: el préstamo 5 es el libro 3 para el socio 4 (Diego)
        int idPrestamo = 5;
        int idLibro = 3;
        int idSocio = 4;

        // Paso 1: el libro deja de estar disponible
        String sqlOcupar = "UPDATE libro SET disponible = FALSE WHERE id_libro = ?";
        // Paso 2: apuntamos el préstamo con la fecha de hoy (CURDATE())
        String sqlPrestar = "INSERT INTO prestamo "
                + "(id_prestamo, id_libro, id_usuario, fecha_prestamo) "
                + "VALUES (?, ?, ?, CURDATE())";

        // La conexión es con la base de datos de la biblioteca
        try (Connection con = ConexionBD.obtenerConexionBiblioteca();
                PreparedStatement psOcupar = con.prepareStatement(sqlOcupar);
                PreparedStatement psPrestar = con.prepareStatement(sqlPrestar)) {

            // 1. EMPEZAR
            con.setAutoCommit(false);

            // 2. LOS PASOS
            // Paso 1: marcamos el libro como prestado
            psOcupar.setInt(1, idLibro);
            psOcupar.executeUpdate();

            // Paso 2: apuntamos el préstamo
            // Si el socio no existe, la FOREIGN KEY da un error y saltamos al catch
            psPrestar.setInt(1, idPrestamo);
            psPrestar.setInt(2, idLibro);
            psPrestar.setInt(3, idSocio);
            psPrestar.executeUpdate();

            // 3. GUARDAR: si hemos llegado hasta aquí, los dos pasos han ido bien
            con.commit();
            System.out.println("[OK] Préstamo " + idPrestamo + " guardado con COMMIT.");
        } catch (SQLException e) {
            // 4. SI HAY UN ERROR: no se llegó al commit(), así que el paso 1 tampoco se
            // guarda
            System.out.println("[X] No se pudo prestar. No se ha guardado nada: " + e.getMessage());
        }
    }
}
