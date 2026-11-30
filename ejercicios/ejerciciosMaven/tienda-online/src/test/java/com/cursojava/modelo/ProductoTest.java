package com.cursojava.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class ProductoTest {

    private static Producto PRODUCTO_A;
    private static Producto PRODUCTO_C;
    private static Producto PRODUCTO_B;

    @BeforeAll
    static void setUp() {
        PRODUCTO_A = new Producto("001", "Producto A", 100, 10);

        PRODUCTO_B = new Producto("003", "Producto C", 150, 10);

        PRODUCTO_C = new Producto("002", "Producto B", 12.5, 10);
    }

    @Test
    void calcularPrecioConIvaTest() {
        double precioConIva = PRODUCTO_A.calcularPrecioConIva();
        // Actividad 4: al cambiar temporalmente el esperado a 999.0, JUnit muestra:
        // expected: <999.0> but was: <121.0>
        // "expected" es el valor esperado y "but was" el valor obtenido.
        assertEquals(121.0, precioConIva, 0.001);
    }

    @Test
    void esCaroTest() {
        boolean esCaro = PRODUCTO_B.esCaro();
        assertTrue(esCaro);
    }

    @Test
    void productoBaratoTest() {
        boolean esCaro = PRODUCTO_C.esCaro();
        assertFalse(esCaro);
    }

    @Test
    void limiteCienTest() {
        boolean esCaro = PRODUCTO_A.esCaro();
        assertFalse(esCaro);
    }

    @Test
    void hayStockTest() {
        boolean hayStockDiez = PRODUCTO_A.hayStock(10);
        boolean hayStockOnce = PRODUCTO_A.hayStock(11);

        assertTrue(hayStockDiez);
        assertFalse(hayStockOnce);
    }
}
