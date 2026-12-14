package com.cursojava.conexion;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

// Esta clase guarda en UN SOLO SITIO los datos para llegar a MySQL.
// Los datos están en src/main/resources/properties.yaml, no en el código.
// No tiene main: no se ejecuta sola, la usan las demás clases
public class ConexionBD {

    private ConexionBD() {
    }

    // private = solo se ven aquí dentro · static = son de la clase · final = no
    // cambian
    private static final String URL;
    private static final String URL_BIBLIOTECA;
    private static final String URL_TIENDA;
    private static final String USUARIO;
    private static final String PASSWORD;

    // Se ejecuta una sola vez, al usar la clase por primera vez: lee el YAML
    static {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/properties.yaml")) {
            if (entrada == null) {
                throw new IllegalStateException("No se encuentra properties.yaml en el proyecto");
            }
            Map<String, Map<String, String>> datos = new Yaml().load(entrada);
            URL = datos.get("bd").get("url");
            URL_BIBLIOTECA = datos.get("bd").get("url_biblioteca");
            URL_TIENDA = datos.get("bd").get("url_tienda");
            USUARIO = datos.get("bd").get("usuario");
            PASSWORD = datos.get("bd").get("password");
        } catch (java.io.IOException e) {
            throw new IllegalStateException("No se pudo leer properties.yaml", e);
        }
    }

    // public static: cualquier clase lo usa escribiendo
    // ConexionBD.obtenerConexion()
    // throws SQLException: si falla, el error lo recoge el catch de quien lo llame
    public static Connection obtenerConexion() throws SQLException {
        // Abre la conexión y se la devuelve a quien la ha pedido
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    // NUEVO (práctica 6): lo mismo, pero con la base de datos biblioteca
    public static Connection obtenerConexionBiblioteca() throws SQLException {
        // Mismo usuario y contraseña: solo cambia la dirección
        return DriverManager.getConnection(URL_BIBLIOTECA, USUARIO, PASSWORD);
    }

    // NUEVO (día 23): lo mismo, pero con la base de datos tienda_objetos
    public static Connection obtenerConexionTienda() throws SQLException {
        // Mismo usuario y contraseña: solo cambia la dirección
        return DriverManager.getConnection(URL_TIENDA, USUARIO, PASSWORD);
    }
}
