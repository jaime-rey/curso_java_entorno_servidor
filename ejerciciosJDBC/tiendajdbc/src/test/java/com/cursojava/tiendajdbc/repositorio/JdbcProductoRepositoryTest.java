package com.cursojava.tiendajdbc.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.modelo.Producto;

// Test de integración contra la BD real. No contamina datos existentes:
// cada test crea su propio producto con un nombre único y lo borra al final.
// Si un test falla, @AfterEach sigue borrando lo que haya quedado.
class JdbcProductoRepositoryTest {

    private JdbcProductoRepository repo;
    private Integer idCreado;

    @BeforeEach
    void setUp() {
        repo = new JdbcProductoRepository();
    }

    @AfterEach
    void limpiar() {
        if (idCreado != null) {
            repo.eliminar(idCreado);
        }
    }

    private Producto crearProductoEnBD() {
        String nombre = "TEST-" + System.nanoTime();
        Producto nuevo = new Producto(0, nombre, new BigDecimal("12.34"), 7);
        assertTrue(repo.insertar(nuevo));
        idCreado = nuevo.getIdProducto();
        return nuevo;
    }

    @Test
    @DisplayName("ciclo CRUD completo")
    void cicloCompleto() {
        Producto creado = crearProductoEnBD();
        assertTrue(creado.getIdProducto() > 0);

        Producto leido = repo.buscarPorId(creado.getIdProducto());
        assertNotNull(leido);
        assertEquals(creado.getNombre(), leido.getNombre());
        assertEquals(new BigDecimal("12.34"), leido.getPrecio());
        assertEquals(7, leido.getStock());

        leido.setStock(20);
        assertTrue(repo.actualizar(leido));

        Producto releido = repo.buscarPorId(creado.getIdProducto());
        assertEquals(20, releido.getStock());

        assertTrue(repo.eliminar(creado.getIdProducto()));
        assertNull(repo.buscarPorId(creado.getIdProducto()));

        idCreado = null;
    }

    @Test
    void buscarPorIdInexistenteDevuelveNull() {
        assertNull(repo.buscarPorId(Integer.MAX_VALUE));
    }

    @Test
    void eliminarInexistenteDevuelveFalse() {
        assertFalse(repo.eliminar(Integer.MAX_VALUE));
    }

    @Test
    void buscarPorNombreEncuentraPorFragmento() {
        Producto creado = crearProductoEnBD();
        List<Producto> encontrados = repo.buscarPorNombre(creado.getNombre().substring(0, 10));
        assertTrue(encontrados.stream().anyMatch(p -> p.getIdProducto() == creado.getIdProducto()));
    }

    @Test
    void actualizarStockSoloCambiaStock() {
        Producto creado = crearProductoEnBD();
        assertTrue(repo.actualizarStock(creado.getIdProducto(), 99));

        Producto releido = repo.buscarPorId(creado.getIdProducto());
        assertEquals(99, releido.getStock());
        assertEquals(creado.getNombre(), releido.getNombre());
        assertEquals(new BigDecimal("12.34"), releido.getPrecio());
    }

    @Test
    void contarDevuelveAlMenosUno() {
        crearProductoEnBD();
        assertTrue(repo.contarTotalProductos() >= 1);
    }
}
