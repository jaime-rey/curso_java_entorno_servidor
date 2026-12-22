package com.cursojava.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Guarda en un solo sitio los datos para conectarse a MySQL.
// No tiene main: la usan los DAO.
public class ConexionBD {

    // Datos de la conexión
    private static final String URL = "jdbc:mysql://localhost:3306/biblioteca_eval";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "TU_CONTRASEÑA"; // cámbiala por la de tu MySQL

    // Abre la conexión y la devuelve. Si falla, el error lo recoge quien llama al
    // método
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
