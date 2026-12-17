package com.cursojava.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

// Esta clase guarda en UN SOLO SITIO los datos para llegar a MySQL.
// Los datos están en src/main/resources/properties.yaml. Si existe properties-local.yaml,
// sus valores tienen prioridad: ahí va el puerto y la contraseña de cada equipo (no se sube a git).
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

    // Se ejecuta una sola vez, al usar la clase por primera vez: lee los YAML
    static {
        Map<String, String> bd = new HashMap<>(leerBd("/properties.yaml"));
        if (ConexionBD.class.getResource("/properties-local.yaml") != null) {
            bd.putAll(leerBd("/properties-local.yaml"));
        }
        URL = bd.get("url");
        URL_BIBLIOTECA = bd.get("url_biblioteca");
        URL_TIENDA = bd.get("url_tienda");
        USUARIO = bd.get("usuario");
        PASSWORD = bd.get("password");
    }

    // Lee el bloque "bd" de un YAML del classpath
    private static Map<String, String> leerBd(String recurso) {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encuentra " + recurso + " en el proyecto");
            }
            Map<String, Map<String, String>> datos = new Yaml().load(entrada);
            return datos.get("bd");
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + recurso, e);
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
