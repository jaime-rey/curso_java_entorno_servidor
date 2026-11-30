package com.cursojava.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ProductoTest {
    @Test
    void calcularPrecioConIvaTest() {
        Producto producto = new Producto("001", "Producto A", 100, 10);
        double precioConIva = producto.calcularPrecioConIva();
        // Actividad 4: al cambiar temporalmente el esperado a 999.0, JUnit muestra:
        // expected: <999.0> but was: <121.0>
        // "expected" es el valor esperado y "but was" el valor obtenido.
        assertEquals(121.0, precioConIva, 0.001);
    }

    @Test
    void esCaroTest() {
        Producto producto = new Producto("001", "Producto A", 250, 10);
        boolean esCaro = producto.esCaro();
        assertTrue(esCaro);
    }

    @Test
    void productoBaratoTest() {
        Producto producto = new Producto("002", "Producto B", 12.5, 10);
        boolean esCaro = producto.esCaro();
        assertFalse(esCaro);
    }

    @Test
    void limiteCienTest() {
        Producto producto = new Producto("003", "Producto C", 100, 10);
        boolean esCaro = producto.esCaro();
        assertFalse(esCaro);
    }

    @Test
    void hayStockTest() {
        Producto producto = new Producto("004", "Producto D", 50, 10);
        boolean hayStockDiez = producto.hayStock(10);
        boolean hayStockOnce = producto.hayStock(11);

        assertTrue(hayStockDiez);
        assertFalse(hayStockOnce);
    }
}
