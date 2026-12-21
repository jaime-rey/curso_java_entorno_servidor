package com.cursojava.tiendajdbc.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.modelo.Cliente;

// Test de integración del ClienteDAO. Usa email y DNI únicos para no chocar
// con los UNIQUE de la tabla ni con datos existentes.
class JdbcClienteRepositoryTest {

    private static final String LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";

    private JdbcClienteRepository repo;
    private Integer idCreado;

    @BeforeEach
    void setUp() {
        repo = new JdbcClienteRepository();
    }

    @AfterEach
    void limpiar() {
        if (idCreado != null) {
            repo.eliminar(idCreado);
        }
    }

    private String emailUnico() {
        return "test-" + UUID.randomUUID() + "@example.com";
    }

    // 8 dígitos del nanoTime + letra calculada. Suficientemente único para
    // tests paralelos aislados en una BD de desarrollo.
    private String dniUnico() {
        int n = (int) (System.nanoTime() % 100000000L);
        String numeros = String.format("%08d", n);
        char letra = LETRAS.charAt(Integer.parseInt(numeros) % 23);
        return numeros + letra;
    }

    @Test
    @DisplayName("ciclo CRUD completo: insertar -> buscarPorId -> actualizar -> eliminar")
    void cicloCompleto() {
        Cliente nuevo = new Cliente(0, "Alberto Test", dniUnico(), emailUnico(), "600111222");
        assertTrue(repo.insertar(nuevo));
        idCreado = nuevo.getIdCliente();
        assertTrue(nuevo.getIdCliente() > 0);

        Cliente leido = repo.buscarPorId(nuevo.getIdCliente());
        assertNotNull(leido);
        assertEquals(nuevo.getNombre(), leido.getNombre());
        assertEquals(nuevo.getDni(), leido.getDni());
        assertEquals(nuevo.getEmail(), leido.getEmail());
        assertEquals("600111222", leido.getTelefono());

        leido.setTelefono(null);
        assertTrue(repo.actualizar(leido));

        Cliente releido = repo.buscarPorId(nuevo.getIdCliente());
        assertNull(releido.getTelefono(), "setNull debería haber guardado NULL en MySQL");

        assertTrue(repo.eliminar(nuevo.getIdCliente()));
        assertNull(repo.buscarPorId(nuevo.getIdCliente()));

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
    void emailDuplicadoFalla() {
        String email = emailUnico();
        Cliente primero = new Cliente(0, "Primero", dniUnico(), email, null);
        assertTrue(repo.insertar(primero));
        idCreado = primero.getIdCliente();

        Cliente duplicado = new Cliente(0, "Duplicado", dniUnico(), email, null);
        assertFalse(repo.insertar(duplicado),
                "El UNIQUE de la columna email debería rechazar el segundo insert");
    }
}
