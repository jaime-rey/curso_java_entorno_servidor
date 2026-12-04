package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import org.junit.jupiter.api.Test;

class InformesDia18Test {
    @Test
    void informesMuestranDatosYCategoriaSinProductos() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:informes;MODE=MySQL", "sa", "");
                Statement statement = connection.createStatement();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                PrintStream salida = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            statement.execute("CREATE TABLE producto (nombre VARCHAR(80), precio DECIMAL(8,2), id_categoria INT)");
            statement.execute("INSERT INTO producto VALUES "
                    + "('Portátil Pro 16GB', 850.00, 1), ('Monitor IPS 24', 149.99, 1), "
                    + "('Tablet 10 pulgadas', 220.00, 1), ('Ratón', 12.50, 3)");

            InformeCategoria.mostrarInforme(connection, 1, salida);
            assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Productos: 3"));
            assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Precio medio: 406,66 €"));

            bytes.reset();
            InformeCategoria.mostrarInforme(connection, 4, salida);
            assertEquals("[!] La categoría 4 no tiene productos." + System.lineSeparator(),
                    bytes.toString(StandardCharsets.UTF_8));

            bytes.reset();
            TopCaros.mostrarTop(connection, salida);
            String[] lineas = bytes.toString(StandardCharsets.UTF_8).split("\\R");
            assertEquals(4, lineas.length);
            assertEquals("1. Portátil Pro 16GB - 850,00 €", lineas[1]);
            assertEquals("2. Tablet 10 pulgadas - 220,00 €", lineas[2]);
            assertEquals("3. Monitor IPS 24 - 149,99 €", lineas[3]);
        }
    }

    @Test
    void retosBuscanProductosYResumenTodasLasCategorias() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:retos;MODE=MySQL", "sa", "");
                Statement statement = connection.createStatement();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                PrintStream salida = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            statement.execute("CREATE TABLE categoria (id_categoria INT PRIMARY KEY, nombre_categoria VARCHAR(50))");
            statement.execute("CREATE TABLE producto (id_producto INT PRIMARY KEY, nombre VARCHAR_IGNORECASE(80), "
                    + "precio DECIMAL(8,2), stock INT, id_categoria INT)");
            statement.execute("INSERT INTO categoria VALUES (1, 'Informática'), (2, 'Audio'), "
                    + "(3, 'Accesorios'), (4, 'Gaming')");
            statement.execute("INSERT INTO producto VALUES "
                    + "(1, 'Portátil Pro 16GB', 850.00, 5, 1), (2, 'Monitor IPS 24', 149.99, 12, 1), "
                    + "(3, 'Tablet 10 pulgadas', 220.00, 8, 1), (4, 'Auriculares Bluetooth', 45.50, 25, 2), "
                    + "(5, 'Altavoz Portátil', 35.00, 18, 2), (6, 'Teclado USB Básico', 19.95, 40, 3), "
                    + "(7, 'Ratón Óptico USB', 12.50, 50, 3)");

            BuscadorProductos.buscar(connection, "usb", salida);
            String usb = bytes.toString(StandardCharsets.UTF_8);
            assertTrue(usb.contains("Teclado USB Básico - 19,95 €"));
            assertTrue(usb.contains("Ratón Óptico USB - 12,50 €"));
            assertTrue(usb.contains("Productos encontrados: 2"));

            bytes.reset();
            BuscadorProductos.buscar(connection, "Portátil", salida);
            String portatil = bytes.toString(StandardCharsets.UTF_8);
            assertTrue(portatil.contains("Portátil Pro 16GB - 850,00 €"));
            assertTrue(portatil.contains("Altavoz Portátil - 35,00 €"));
            assertTrue(portatil.contains("Productos encontrados: 2"));

            bytes.reset();
            BuscadorProductos.buscar(connection, "impresora", salida);
            assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("[!] No se encontraron productos."));
            assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Productos encontrados: 0"));

            bytes.reset();
            ResumenCategoriasJDBC.mostrarResumen(connection, salida);
            String[] lineas = bytes.toString(StandardCharsets.UTF_8).split("\\R");
            assertEquals(5, lineas.length);
            assertEquals("Accesorios: 2 productos, 90 unidades", lineas[0]);
            assertEquals("Audio: 2 productos, 43 unidades", lineas[1]);
            assertEquals("Informática: 3 productos, 25 unidades", lineas[2]);
            assertEquals("Gaming: 0 productos, 0 unidades (sin productos)", lineas[3]);
            assertEquals("Total de unidades: 158", lineas[4]);
        }
    }
}
