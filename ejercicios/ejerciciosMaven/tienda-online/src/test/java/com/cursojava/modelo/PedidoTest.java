package com.cursojava.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class PedidoTest {

    private static Cliente cliente;
    private static Producto tecladoParaTotal;
    private static Producto monitorParaTotal;
    private static Producto tecladoParaStock;
    private static Pedido pedidoTotal;
    private static Pedido pedidoStock;
    private static Producto ratonSinStock;
    private static Pedido pedidoSinStock;

    @BeforeAll
    static void inicializarDatos() {
        cliente = new Cliente("Juan", "Pérez", "juan.perez@example.com");

        tecladoParaTotal = new Producto("001", "Teclado", 25, 10);
        monitorParaTotal = new Producto("002", "Monitor", 150, 10);
        pedidoTotal = new Pedido(1, cliente);

        tecladoParaStock = new Producto("001", "Teclado", 25, 10);
        pedidoStock = new Pedido(1, cliente);

        ratonSinStock = new Producto("003", "Ratón", 40, 3);
        pedidoSinStock = new Pedido(2, cliente);
    }

    @Test
    void totalDelPedidoTest() {
        pedidoTotal.agregarProducto(tecladoParaTotal, 2);
        pedidoTotal.agregarProducto(monitorParaTotal, 1);

        assertEquals(200, pedidoTotal.getTotal());
    }

    @Test
    void descuentaStockTest() {
        pedidoStock.agregarProducto(tecladoParaStock, 2);

        assertEquals(8, tecladoParaStock.getStock());
    }

    @Test
    void sinStockLanzaExcepcionTest() {
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> pedidoSinStock.agregarProducto(ratonSinStock, 5));

        assertEquals("No hay stock suficiente de Ratón", excepcion.getMessage());
        assertEquals(3, ratonSinStock.getStock());
    }
}
