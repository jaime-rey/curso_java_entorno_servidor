package com.cursojava.tiendajdbc.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

// Guarda en UN SOLO SITIO los datos para llegar a MySQL.
// Lee properties.yaml y, si existe, properties-local.yaml (tiene prioridad).
public final class ConexionBD {

    private ConexionBD() {
    }

    private static final String URL;
    private static final String USUARIO;
    private static final String PASSWORD;

    static {
        Map<String, String> bd = new HashMap<>(leerBd("/properties.yaml"));
        if (ConexionBD.class.getResource("/properties-local.yaml") != null) {
            bd.putAll(leerBd("/properties-local.yaml"));
        }
        URL = bd.get("url");
        USUARIO = bd.get("usuario");
        PASSWORD = bd.get("password");
    }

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

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
