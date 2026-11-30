package com.cursojava.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.cursojava.modelo.Producto;

public class AlmacenTest {
    private static Almacen almacen;
    private static Producto producto;

    @BeforeAll
    static void setup() {
        almacen = new Almacen();
        producto = new Producto("001", "Teclado", 25, 10);
        almacen.agregarProducto(producto);
    }

    @Test
    void buscarCodigoExistenteTest() {

        assertEquals(producto, almacen.buscarPorCodigo("001"));
        assertNotNull(almacen.buscarPorCodigo("001"));
        assertEquals("Teclado", almacen.buscarPorCodigo("001").getNombre());

    }

    @Test
    void buscarCodigoInexistenteTest() {
        assertNull(almacen.buscarPorCodigo("002"));
    }
}