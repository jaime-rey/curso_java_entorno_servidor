package com.cursojava.tiendajdbc.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.dto.DatosProducto;
import com.cursojava.tiendajdbc.fake.FakeProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.util.Result;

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

    private ErrorProducto errorDe(Result<Producto, ErrorProducto> r) {
        assertTrue(r.isErr(), "Se esperaba Err pero fue Ok");
        return ((Result.Err<Producto, ErrorProducto>) r).error();
    }

    @Nested
    @DisplayName("alta")
    class Alta {

        @Test
        void guardaYAsignaId() {
            Result<Producto, ErrorProducto> r = servicio.alta(datosValidos());
            assertTrue(r.isOk());
            assertTrue(r.orElseThrow().getIdProducto() > 0);
            assertEquals("Teclado", r.orElseThrow().getNombre());
        }

        @Test
        void recortaEspaciosDelNombre() {
            Producto p = servicio.alta(
                    new DatosProducto("  Teclado  ", new BigDecimal("50"), 10)).orElseThrow();
            assertEquals("Teclado", p.getNombre());
        }

        @Test
        void rechazaNombreVacioConMotivo() {
            assertEquals(ErrorProducto.NOMBRE_VACIO, errorDe(
                    servicio.alta(new DatosProducto("   ", new BigDecimal("50"), 10))));
            assertEquals(0, repo.contarTotalProductos());
        }

        @Test
        void rechazaPrecioCero() {
            assertEquals(ErrorProducto.PRECIO_INVALIDO, errorDe(
                    servicio.alta(new DatosProducto("X", BigDecimal.ZERO, 10))));
        }

        @Test
        void rechazaPrecioNegativo() {
            assertEquals(ErrorProducto.PRECIO_INVALIDO, errorDe(
                    servicio.alta(new DatosProducto("X", new BigDecimal("-1"), 10))));
        }

        @Test
        void aceptaStockCero() {
            assertTrue(servicio.alta(new DatosProducto("X", new BigDecimal("10"), 0)).isOk());
        }

        @Test
        void rechazaStockNegativo() {
            assertEquals(ErrorProducto.STOCK_NEGATIVO, errorDe(
                    servicio.alta(new DatosProducto("X", new BigDecimal("10"), -1))));
        }
    }

    @Nested
    @DisplayName("modificar")
    class Modificar {

        @Test
        void modificaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();

            Producto p = servicio.modificar(id,
                    new DatosProducto("Teclado V2", new BigDecimal("55.00"), 8)).orElseThrow();

            assertEquals("Teclado V2", p.getNombre());
            assertEquals(new BigDecimal("55.00"), p.getPrecio());
            assertEquals(8, p.getStock());
        }

        @Test
        void inexistenteDevuelveNoEncontrado() {
            assertEquals(ErrorProducto.NO_ENCONTRADO, errorDe(servicio.modificar(999, datosValidos())));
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

            Producto p = servicio.subirPrecio(id, new BigDecimal("10")).orElseThrow();

            assertEquals(new BigDecimal("32.45"), p.getPrecio());
        }

        @Test
        void inexistente() {
            assertEquals(ErrorProducto.NO_ENCONTRADO, errorDe(
                    servicio.subirPrecio(999, new BigDecimal("10"))));
        }

        @Test
        void porcentajeCeroRechazado() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertEquals(ErrorProducto.PORCENTAJE_INVALIDO, errorDe(
                    servicio.subirPrecio(id, BigDecimal.ZERO)));
        }
    }

    @Nested
    @DisplayName("reponerStock")
    class ReponerStock {

        @Test
        void sumaAlStockActual() {
            int id = servicio.alta(new DatosProducto("X", new BigDecimal("10"), 5))
                    .orElseThrow().getIdProducto();

            Producto p = servicio.reponerStock(id, 7).orElseThrow();

            assertEquals(12, p.getStock());
        }

        @Test
        void rechazaUnidadesCero() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertEquals(ErrorProducto.UNIDADES_INVALIDAS, errorDe(servicio.reponerStock(id, 0)));
        }

        @Test
        void rechazaUnidadesNegativas() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdProducto();
            assertEquals(ErrorProducto.UNIDADES_INVALIDAS, errorDe(servicio.reponerStock(id, -5)));
        }

        @Test
        void inexistente() {
            assertEquals(ErrorProducto.NO_ENCONTRADO, errorDe(servicio.reponerStock(999, 5)));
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
