package com.cursojava.tiendajdbc.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.conexion.ConexionBD;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.Iva;
import com.cursojava.tiendajdbc.modelo.LineaFactura;
import com.cursojava.tiendajdbc.modelo.Producto;

// Test de integración del FacturaDAO. Crea cliente y producto propios con
// identificadores únicos, de modo que no toca ni la seed ni facturas previas.
// Limpia todo en @AfterEach.
class JdbcFacturaRepositoryTest {

    private static final String LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";

    private JdbcFacturaRepository facturaRepo;
    private JdbcProductoRepository productoRepo;
    private JdbcClienteRepository clienteRepo;

    private Cliente cliente;
    private Producto producto;
    private Integer idFactura;

    @BeforeEach
    void setUp() {
        facturaRepo = new JdbcFacturaRepository();
        productoRepo = new JdbcProductoRepository();
        clienteRepo = new JdbcClienteRepository();

        cliente = new Cliente(0, "Test " + UUID.randomUUID(),
                dniUnico(), emailUnico(), null);
        assertTrue(clienteRepo.insertar(cliente));

        producto = new Producto(0, "TestProd-" + System.nanoTime(),
                new BigDecimal("10.00"), 20, Iva.GENERAL);
        assertTrue(productoRepo.insertar(producto));
    }

    @AfterEach
    void limpiar() throws SQLException {
        // Orden inverso al de creación por las FKs: líneas -> factura -> producto -> cliente.
        if (idFactura != null) {
            try (Connection con = ConexionBD.obtenerConexion();
                 PreparedStatement ps1 = con.prepareStatement("DELETE FROM linea_factura WHERE id_factura = ?");
                 PreparedStatement ps2 = con.prepareStatement("DELETE FROM factura WHERE id_factura = ?")) {
                ps1.setInt(1, idFactura); ps1.executeUpdate();
                ps2.setInt(1, idFactura); ps2.executeUpdate();
            }
        }
        if (producto != null) productoRepo.eliminar(producto.getIdProducto());
        if (cliente != null) clienteRepo.eliminar(cliente.getIdCliente());
    }

    private String emailUnico() {
        return "test-" + UUID.randomUUID() + "@example.com";
    }

    private String dniUnico() {
        int n = (int) (System.nanoTime() % 100000000L);
        String numeros = String.format("%08d", n);
        char letra = LETRAS.charAt(Integer.parseInt(numeros) % 23);
        return numeros + letra;
    }

    private Factura crearFacturaConLineas(int cantidad) {
        Factura f = new Factura(cliente.getIdCliente(), cliente.getNombre(), cliente.getDni());
        f.agregarLinea(new LineaFactura(
                producto.getIdProducto(), producto.getNombre(),
                cantidad, producto.getPrecio(), producto.getTipoIva()));
        return f;
    }

    @Test
    @DisplayName("ciclo completo: crear -> buscarPorId con JOIN -> verificar descuento de stock")
    void cicloCompleto() {
        Factura f = crearFacturaConLineas(3);
        assertTrue(facturaRepo.crearFactura(f));
        idFactura = f.getIdFactura();
        assertTrue(idFactura > 0);

        Factura leida = facturaRepo.buscarPorId(idFactura);
        assertNotNull(leida);
        assertEquals(cliente.getNombre(), leida.getNombreCliente());
        assertEquals(cliente.getDni(), leida.getDniCliente());
        assertEquals(1, leida.getLineas().size());
        assertEquals(3, leida.getLineas().get(0).getCantidad());

        // Stock descontado: 20 - 3 = 17.
        assertEquals(17, productoRepo.buscarPorId(producto.getIdProducto()).getStock());
    }

    @Test
    @DisplayName("sin stock suficiente: rollback, nada se guarda, stock intacto")
    void sinStockHaceRollback() {
        int stockInicial = producto.getStock();

        Factura f = crearFacturaConLineas(stockInicial + 1);
        assertFalse(facturaRepo.crearFactura(f));

        // Nada guardado: el id de factura que se asignó dentro del método se gastó
        // en el AUTO_INCREMENT, pero la fila se deshizo. buscarPorId con el id
        // asignado antes del rollback debe devolver null.
        if (f.getIdFactura() > 0) {
            assertNull(facturaRepo.buscarPorId(f.getIdFactura()),
                    "El rollback debería haber borrado la cabecera");
        }
        assertEquals(stockInicial,
                productoRepo.buscarPorId(producto.getIdProducto()).getStock(),
                "El stock no debería haber cambiado");
    }

    @Test
    void listarPorClienteTraeLaFactura() {
        Factura f = crearFacturaConLineas(2);
        facturaRepo.crearFactura(f);
        idFactura = f.getIdFactura();

        assertTrue(facturaRepo.listarPorCliente(cliente.getIdCliente()).stream()
                .anyMatch(x -> x.getIdFactura() == idFactura));
    }

    @Test
    void buscarPorIdInexistenteDevuelveNull() {
        assertNull(facturaRepo.buscarPorId(Integer.MAX_VALUE));
    }

    @Test
    void totalFacturadoNoEsNegativoNiNull() {
        // No depende de la seed: solo comprueba contrato.
        assertNotNull(facturaRepo.totalFacturado());
        assertTrue(facturaRepo.totalFacturado().signum() >= 0);
    }
}
