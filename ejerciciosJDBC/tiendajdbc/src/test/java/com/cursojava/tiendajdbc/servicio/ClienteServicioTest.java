package com.cursojava.tiendajdbc.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.fake.FakeClienteRepository;
import com.cursojava.tiendajdbc.modelo.Cliente;

class ClienteServicioTest {

    private FakeClienteRepository repo;
    private ClienteServicio servicio;

    @BeforeEach
    void setUp() {
        repo = new FakeClienteRepository();
        servicio = new ClienteServicio(repo);
    }

    private DatosCliente datosValidos() {
        return new DatosCliente("Jaime Rey", "jaime@example.com", "600111222");
    }

    @Nested
    @DisplayName("alta")
    class Alta {

        @Test
        void guardaYAsignaId() {
            Optional<Cliente> guardado = servicio.alta(datosValidos());
            assertTrue(guardado.isPresent());
            assertTrue(guardado.get().getIdCliente() > 0);
        }

        @Test
        void rechazaNombreVacio() {
            assertTrue(servicio.alta(
                    new DatosCliente("   ", "ok@example.com", "600111222")).isEmpty());
        }

        @Test
        void rechazaEmailSinArroba() {
            assertTrue(servicio.alta(
                    new DatosCliente("X", "noesvalido.com", null)).isEmpty());
        }

        @Test
        void rechazaEmailSinDominio() {
            assertTrue(servicio.alta(
                    new DatosCliente("X", "yo@", null)).isEmpty());
        }

        @Test
        void telefonoBlancoSeNormalizaANull() {
            Cliente c = servicio.alta(
                    new DatosCliente("X", "x@example.com", "   ")).orElseThrow();
            assertNull(c.getTelefono());
        }

        @Test
        void telefonoNullQuedaNull() {
            Cliente c = servicio.alta(
                    new DatosCliente("X", "x@example.com", null)).orElseThrow();
            assertNull(c.getTelefono());
        }

        @Test
        void emailDuplicadoDevuelveEmpty() {
            servicio.alta(datosValidos());
            Optional<Cliente> segundo = servicio.alta(
                    new DatosCliente("Otro", "jaime@example.com", null));
            assertTrue(segundo.isEmpty());
        }
    }

    @Nested
    @DisplayName("modificar")
    class Modificar {

        @Test
        void modificaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdCliente();

            Optional<Cliente> cambiado = servicio.modificar(id,
                    new DatosCliente("Jaime R.", "jaime@example.com", "699999999"));

            assertEquals("Jaime R.", cambiado.orElseThrow().getNombre());
            assertEquals("699999999", cambiado.orElseThrow().getTelefono());
        }

        @Test
        void inexistenteDevuelveEmpty() {
            assertTrue(servicio.modificar(999, datosValidos()).isEmpty());
        }
    }

    @Nested
    @DisplayName("eliminar")
    class Eliminar {

        @Test
        void eliminaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdCliente();
            assertTrue(servicio.eliminar(id));
        }

        @Test
        void inexistenteDevuelveFalse() {
            assertFalse(servicio.eliminar(999));
        }
    }
}
