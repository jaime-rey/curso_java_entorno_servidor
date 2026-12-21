package com.cursojava.tiendajdbc.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.dto.NuevaFactura;
import com.cursojava.tiendajdbc.dto.NuevaFactura.NuevaLinea;
import com.cursojava.tiendajdbc.fake.FakeClienteRepository;
import com.cursojava.tiendajdbc.fake.FakeFacturaRepository;
import com.cursojava.tiendajdbc.fake.FakeProductoRepository;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.Iva;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.util.Result;

class FacturaServicioTest {

    private FakeClienteRepository clienteRepo;
    private FakeProductoRepository productoRepo;
    private FakeFacturaRepository facturaRepo;
    private FacturaServicio servicio;

    private int idCliente;
    private int idTeclado;
    private int idRaton;

    @BeforeEach
    void setUp() {
        clienteRepo = new FakeClienteRepository();
        productoRepo = new FakeProductoRepository();
        facturaRepo = new FakeFacturaRepository(productoRepo);
        servicio = new FacturaServicio(facturaRepo, productoRepo, clienteRepo);

        // Semilla mínima: 1 cliente, 2 productos con stock.
        Cliente c = new Cliente(0, "Lucía Hernández", "12345678Z", "lucia@example.com", null);
        clienteRepo.insertar(c);
        idCliente = c.getIdCliente();

        Producto teclado = new Producto(0, "Teclado", new BigDecimal("59.95"), 10, Iva.GENERAL);
        productoRepo.insertar(teclado);
        idTeclado = teclado.getIdProducto();

        Producto raton = new Producto(0, "Ratón", new BigDecimal("29.50"), 20, Iva.GENERAL);
        productoRepo.insertar(raton);
        idRaton = raton.getIdProducto();
    }

    private ErrorFactura errorDe(Result<Factura, ErrorFactura> r) {
        assertTrue(r.isErr(), "Se esperaba Err pero fue Ok");
        return ((Result.Err<Factura, ErrorFactura>) r).error();
    }

    @Nested
    @DisplayName("crearFactura")
    class CrearFactura {

        @Test
        void guardaYAsignaId() {
            Result<Factura, ErrorFactura> r = servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 1))));

            Factura f = r.orElseThrow();
            assertTrue(f.getIdFactura() > 0);
            assertEquals("Lucía Hernández", f.getNombreCliente());
            assertEquals("12345678Z", f.getDniCliente());
        }

        @Test
        void congelaPrecioYIvaDelProducto() {
            Factura f = servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 2))))
                    .orElseThrow();

            assertEquals(new BigDecimal("59.95"), f.getLineas().get(0).getPrecioUnitario());
            assertEquals(Iva.GENERAL, f.getLineas().get(0).getTipoIva());
        }

        @Test
        void descuentaStock() {
            servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 3))));

            assertEquals(7, productoRepo.buscarPorId(idTeclado).getStock());
        }

        @Test
        void sinLineasDevuelveMotivo() {
            assertEquals(ErrorFactura.SIN_LINEAS, errorDe(
                    servicio.crearFactura(new NuevaFactura(idCliente, List.of()))));
        }

        @Test
        void clienteInexistenteDevuelveMotivo() {
            assertEquals(ErrorFactura.CLIENTE_NO_ENCONTRADO, errorDe(
                    servicio.crearFactura(
                            new NuevaFactura(999, List.of(new NuevaLinea(idTeclado, 1))))));
        }

        @Test
        void productoInexistenteDevuelveMotivo() {
            assertEquals(ErrorFactura.PRODUCTO_NO_ENCONTRADO, errorDe(
                    servicio.crearFactura(
                            new NuevaFactura(idCliente, List.of(new NuevaLinea(999, 1))))));
        }

        @Test
        void cantidadCeroDevuelveMotivo() {
            assertEquals(ErrorFactura.CANTIDAD_INVALIDA, errorDe(
                    servicio.crearFactura(
                            new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 0))))));
        }

        @Test
        void sinStockDevuelveMotivoYNoDescuenta() {
            int stockInicialRaton = productoRepo.buscarPorId(idRaton).getStock();

            Result<Factura, ErrorFactura> r = servicio.crearFactura(new NuevaFactura(idCliente,
                    List.of(new NuevaLinea(idRaton, 5), new NuevaLinea(idTeclado, 1000))));

            assertEquals(ErrorFactura.SIN_STOCK, errorDe(r));
            // Ninguna línea toca el stock: rollback efectivo.
            assertEquals(stockInicialRaton, productoRepo.buscarPorId(idRaton).getStock());
        }
    }

    @Nested
    @DisplayName("verFactura")
    class VerFactura {

        @Test
        void existentePinta() {
            int id = servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 1))))
                    .orElseThrow().getIdFactura();

            assertNotNull(servicio.verFactura(id).orElseThrow());
        }

        @Test
        void inexistenteDevuelveMotivo() {
            assertEquals(ErrorFactura.NO_ENCONTRADA, errorDe(servicio.verFactura(999)));
        }
    }

    @Nested
    @DisplayName("consultas")
    class Consultas {

        @Test
        void totalFacturadoSumaTodosLosTotales() {
            servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idTeclado, 1))));
            servicio.crearFactura(
                    new NuevaFactura(idCliente, List.of(new NuevaLinea(idRaton, 2))));

            BigDecimal esperado = new BigDecimal("59.95").add(new BigDecimal("29.50").multiply(BigDecimal.valueOf(2)));
            BigDecimal conIva = esperado.multiply(new BigDecimal("1.21")).setScale(2, java.math.RoundingMode.HALF_UP);
            assertEquals(conIva, servicio.totalFacturado());
        }

        @Test
        void listarPorClienteInexistenteDevuelveEmpty() {
            assertTrue(servicio.listarPorCliente(999).isEmpty());
        }

        @Test
        void listarPorClienteExistenteSinFacturasDevuelveListaVacia() {
            assertTrue(servicio.listarPorCliente(idCliente).orElseThrow().isEmpty());
        }
    }
}
