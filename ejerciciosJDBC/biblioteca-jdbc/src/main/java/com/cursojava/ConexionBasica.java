package com.cursojava;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;
import java.util.regex.Pattern;

import com.cursojava.model.Libro;

public class ConexionBasica {
    // Las credenciales se leen de src/main/resources/db.properties,
    // que no se sube a git (hay una plantilla en db.properties.example)
    private static final Properties DB = cargarPropiedades();

    private static final ArrayList<Libro> libros = new ArrayList<>();

    // Datos de la conexión a la biblioteca: por defecto los de db.properties;
    // los tests los cambian para usar una base H2 en memoria
    private static String urlBiblioteca = DB.getProperty("db.url.biblioteca");
    private static String usuarioBiblioteca = DB.getProperty("db.user");
    private static String passwordBiblioteca = DB.getProperty("db.password");

    private static final String SQL_SELECT = "SELECT id_libro, titulo, autor, disponible FROM libro";

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConexionBasica.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "No se encuentra db.properties: cópialo desde db.properties.example y pon tus credenciales");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo db.properties", e);
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DB.getProperty("db.url"),
                DB.getProperty("db.user"),
                DB.getProperty("db.password"));
    }

    public static Connection getConnectionBiblioteca() throws SQLException {
        return DriverManager.getConnection(urlBiblioteca, usuarioBiblioteca, passwordBiblioteca);
    }

    // Solo para los tests: cambia la base de datos que usan los DAO de la biblioteca
    static void usarBaseDeDatosDePrueba(String url, String usuario, String password) {
        urlBiblioteca = url;
        usuarioBiblioteca = usuario;
        passwordBiblioteca = password;
    }

    public static Connection getConnection(String database) throws SQLException {
        return DriverManager.getConnection(
                urlParaBaseDatos(DB.getProperty("db.url"), database),
                DB.getProperty("db.user"),
                DB.getProperty("db.password"));
    }

    static String urlParaBaseDatos(String url, String database) {
        if (database == null || !Pattern.matches("[A-Za-z0-9_$-]+", database)) {
            throw new IllegalArgumentException("El nombre de la base de datos no es válido.");
        }
        String prefix = "jdbc:mysql://";
        if (url == null || !url.startsWith(prefix)) {
            throw new IllegalArgumentException("db.url debe ser una URL JDBC de MySQL.");
        }

        int queryStart = url.indexOf('?');
        String serverAndPath = queryStart < 0 ? url : url.substring(0, queryStart);
        String query = queryStart < 0 ? "" : url.substring(queryStart);
        int pathStart = serverAndPath.indexOf('/', prefix.length());
        String server = pathStart < 0
                ? serverAndPath + "/"
                : serverAndPath.substring(0, pathStart + 1);
        return server + database + query;
    }

    public static void main(String[] args) {
        try (Connection connection = getConnectionBiblioteca();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(SQL_SELECT)) {

            System.out.println("Conexión exitosa a la base de datos.");

            System.out.println("Ejecutando consulta: " + SQL_SELECT);

            while (resultSet.next()) {
                int idLibro = resultSet.getInt("id_libro");
                String titulo = resultSet.getString("titulo");
                String autor = resultSet.getString("autor");
                boolean disponible = resultSet.getBoolean("disponible");
                System.out.println("ID: " + idLibro + ", Título: " + titulo + ", Autor: " + autor);

                System.out.println("Creamos un objeto de la clase Libro");
                Libro libro = new Libro(idLibro, titulo, autor, disponible);
                System.out.println("Objeto Libro creado: " + libro);
                System.out.println("Accedemos a los atributos usando los getters:");
                System.out.println("ID: " + libro.getIdLibro() + ", Título: " + libro.getTitulo() + ", Autor: "
                        + libro.getAutor());
                libros.add(libro);
            }

            System.out.println("Lista de libros obtenida:");
            for (Libro l : libros) {
                System.out.println(
                        "ID: " + l.getIdLibro() + ", Título: " + l.getTitulo() + ", Autor: " + l.getAutor());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
