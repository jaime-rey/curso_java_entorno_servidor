package com.cursojava.tiendajdbc.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.dto.DatosProducto;
import com.cursojava.tiendajdbc.fake.FakeProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;

class ProductoServicioTest {

    private FakeProductoRepository repo;
    private ProductoServicio servicio;

    @BeforeEach
    void setUp() {
        repo = new FakeProductoRepository();
        servicio = new ProductoServicio(repo);
    }

    private DatosProducto datosValidos() {
        return new DatosProducto("Teclado", new BigDecimal("50.00"), 10);
    }

    @Nested
    @DisplayName("alta")
    class Alta {

        @Test
        void guardaYAsignaId() {
            Optional<Producto> guardado = servicio.alta(datosValidos());
            assertTrue(guardado.isPresent());
            assertTrue(guardado.get().getIdProducto() > 0);
            assertEquals("Teclado", guardado.get().getNombre());
        }

        @Test
        void recortaEspaciosDelNombre() {
            Optional<Producto> guardado = servicio.alta(
                    new DatosProducto("  Teclado  ", new BigDecimal("50"), 10));
            assertEquals("Teclado", guardado.orElseThrow().getNombre());
        }

        @Test
        void rechazaNombreVacio() {
            assertTrue(servicio.alta(new DatosProducto("   ", new BigDecimal("50"), 10)).isEmpty());
            assertEquals(0, repo.contarTotalProductos());
        }

        @Test
        void rechazaPrecioCero() {
            assertTrue(servicio.alta(new DatosProducto("X", BigDecimal.ZERO, 10)).isEmpty());
        }

        @Test
        void rechazaPrecioNegativo() {
            assertTrue(servicio.alta(new DatosProducto("X", new BigDecimal("-1"), 10)).isEmpty());
        }

        @Test
        void aceptaStockCero() {
            assertTrue(servicio.alta(new DatosProducto("X", new BigDecimal("10"), 0)).isPresent());
        }

        @Test
        void rechazaStockNegativo() {
            assertTrue(servicio.alta(new DatosProducto("X", new BigDecimal("10"), -1)).isEmpty());
        }
    }

    @Nested
    @DisplayName("modificar")
    class Modificar {

        @Test
        void modificaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();

            Optional<Producto> cambiado = servicio.modificar(id,
                    new DatosProducto("Teclado V2", new BigDecimal("55.00"), 8));

            assertEquals("Teclado V2", cambiado.orElseThrow().getNombre());
            assertEquals(new BigDecimal("55.00"), cambiado.orElseThrow().getPrecio());
            assertEquals(8, cambiado.orElseThrow().getStock());
        }

        @Test
        void inexistenteDevuelveEmpty() {
            assertTrue(servicio.modificar(999, datosValidos()).isEmpty());
        }

        @Test
        void datosInvalidosNoLlamanAlRepo() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            Producto antes = repo.buscarPorId(id);

            servicio.modificar(id, new DatosProducto("", new BigDecimal("55"), 8));

            assertSame(antes, repo.buscarPorId(id));
        }
    }

    @Nested
    @DisplayName("eliminar")
    class Eliminar {

        @Test
        void eliminaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertTrue(servicio.eliminar(id));
            assertEquals(0, repo.contarTotalProductos());
        }

        @Test
        void inexistenteDevuelveFalse() {
            assertFalse(servicio.eliminar(999));
        }
    }

    @Nested
    @DisplayName("subirPrecio")
    class SubirPrecio {

        @Test
        void subirDiezPorCiento() {
            int id = servicio.alta(new DatosProducto("X", new BigDecimal("29.50"), 10))
                    .orElseThrow().getIdProducto();

            Optional<Producto> resultado = servicio.subirPrecio(id, new BigDecimal("10"));

            assertEquals(new BigDecimal("32.45"), resultado.orElseThrow().getPrecio());
        }

        @Test
        void inexistente() {
            assertTrue(servicio.subirPrecio(999, new BigDecimal("10")).isEmpty());
        }
    }

    @Nested
    @DisplayName("reponerStock")
    class ReponerStock {

        @Test
        void sumaAlStockActual() {
            int id = servicio.alta(new DatosProducto("X", new BigDecimal("10"), 5))
                    .orElseThrow().getIdProducto();

            Optional<Producto> resultado = servicio.reponerStock(id, 7);

            assertEquals(12, resultado.orElseThrow().getStock());
        }

        @Test
        void rechazaUnidadesCero() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertTrue(servicio.reponerStock(id, 0).isEmpty());
        }

        @Test
        void rechazaUnidadesNegativas() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertTrue(servicio.reponerStock(id, -5).isEmpty());
        }

        @Test
        void inexistente() {
            assertTrue(servicio.reponerStock(999, 5).isEmpty());
        }
    }

    @Nested
    @DisplayName("buscarPorNombre")
    class BuscarPorNombre {

        @Test
        void textoEnBlancoDevuelveListaVacia() {
            servicio.alta(datosValidos());
            assertTrue(servicio.buscarPorNombre("   ").isEmpty());
            assertTrue(servicio.buscarPorNombre("").isEmpty());
            assertTrue(servicio.buscarPorNombre(null).isEmpty());
        }

        @Test
        void filtra() {
            servicio.alta(new DatosProducto("Teclado RGB", new BigDecimal("50"), 1));
            servicio.alta(new DatosProducto("Ratón", new BigDecimal("20"), 1));

            List<Producto> resultado = servicio.buscarPorNombre("teclado");

            assertEquals(1, resultado.size());
            assertEquals("Teclado RGB", resultado.get(0).getNombre());
        }
    }
}
