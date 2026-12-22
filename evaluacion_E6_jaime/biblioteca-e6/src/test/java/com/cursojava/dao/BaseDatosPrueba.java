package com.cursojava.dao;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Properties;
import java.util.logging.Logger;

// Ayudante de los tests: hace que ConexionBD llegue a una base H2 en memoria y no a MySQL.
// Es un driver JDBC falso que atiende las direcciones jdbc:mysql y devuelve conexiones de H2,
// así no hay que cambiar nada en ConexionBD
class BaseDatosPrueba implements Driver {

    private static final String URL_MYSQL = "jdbc:mysql:";
    private static final String URL_H2 = "jdbc:h2:mem:biblioteca;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    // Se ejecuta una sola vez: quita el driver de MySQL y pone este en su lugar
    static {
        try {
            for (Driver driver : Collections.list(DriverManager.getDrivers())) {
                if (driver.acceptsURL(URL_MYSQL + "//localhost:3306/biblioteca_eval")) {
                    DriverManager.deregisterDriver(driver);
                }
            }
            DriverManager.registerDriver(new BaseDatosPrueba());
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo preparar la base de datos de prueba", e);
        }
    }

    // Deja la base como recién creada. Se llama antes de cada test
    static void reiniciar() throws SQLException {
        try (Connection con = conectarH2(); Statement st = con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("RUNSCRIPT FROM 'classpath:esquema_prueba.sql' CHARSET 'UTF-8'");
        }
    }

    private static Connection conectarH2() throws SQLException {
        Properties datos = new Properties();
        datos.setProperty("user", "sa");
        datos.setProperty("password", "");
        return new org.h2.Driver().connect(URL_H2, datos);
    }

    // ---------- Métodos que obliga a tener la interfaz Driver ----------

    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        // null significa "esta dirección no es mía"
        return acceptsURL(url) ? conectarH2() : null;
    }

    @Override
    public boolean acceptsURL(String url) {
        return url.startsWith(URL_MYSQL);
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
        return new DriverPropertyInfo[0];
    }

    @Override
    public int getMajorVersion() {
        return 1;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return false;
    }

    @Override
    public Logger getParentLogger() {
        return Logger.getGlobal();
    }
}
