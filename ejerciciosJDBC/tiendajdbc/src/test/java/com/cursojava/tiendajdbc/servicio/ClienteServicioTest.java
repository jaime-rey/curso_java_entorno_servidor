package com.cursojava.tiendajdbc.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.fake.FakeClienteRepository;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.util.Result;

class ClienteServicioTest {

    private static final String DNI_1 = "12345678Z";
    private static final String DNI_2 = "87654321X";
    private static final String NIE   = "X1234567L";

    private FakeClienteRepository repo;
    private ClienteServicio servicio;

    @BeforeEach
    void setUp() {
        repo = new FakeClienteRepository();
        servicio = new ClienteServicio(repo);
    }

    private DatosCliente datosValidos() {
        return new DatosCliente("Jaime Rey", DNI_1, "jaime@example.com", "600111222");
    }

    // Helper: extrae el error de un Result sabiendo que es Err.
    private ErrorCliente errorDe(Result<Cliente, ErrorCliente> r) {
        assertTrue(r.isErr(), "Se esperaba Err pero fue Ok");
        return ((Result.Err<Cliente, ErrorCliente>) r).error();
    }

    @Nested
    @DisplayName("alta")
    class Alta {

        @Test
        void guardaYAsignaId() {
            Result<Cliente, ErrorCliente> resultado = servicio.alta(datosValidos());
            assertTrue(resultado.isOk());
            assertTrue(resultado.orElseThrow().getIdCliente() > 0);
        }

        @Test
        void rechazaNombreVacioConMotivo() {
            assertEquals(ErrorCliente.NOMBRE_VACIO, errorDe(servicio.alta(
                    new DatosCliente("   ", DNI_1, "ok@example.com", null))));
        }

        @Test
        void rechazaEmailInvalidoConMotivo() {
            assertEquals(ErrorCliente.EMAIL_INVALIDO, errorDe(servicio.alta(
                    new DatosCliente("X", DNI_1, "noesvalido.com", null))));
        }

        @Test
        void rechazaDniLetraIncorrectaConMotivo() {
            assertEquals(ErrorCliente.DNI_INVALIDO, errorDe(servicio.alta(
                    new DatosCliente("X", "12345678A", "x@example.com", null))));
        }

        @Test
        void rechazaDniConFormatoErroneo() {
            assertEquals(ErrorCliente.DNI_INVALIDO, errorDe(servicio.alta(
                    new DatosCliente("X", "123", "x@example.com", null))));
        }

        @Test
        void aceptaNieValido() {
            assertTrue(servicio.alta(
                    new DatosCliente("X", NIE, "x@example.com", null)).isOk());
        }

        @Test
        void telefonoBlancoSeNormalizaANull() {
            Cliente c = servicio.alta(
                    new DatosCliente("X", DNI_1, "x@example.com", "   ")).orElseThrow();
            assertNull(c.getTelefono());
        }

        @Test
        void emailDuplicadoDevuelveMotivoDuplicado() {
            servicio.alta(datosValidos());
            assertEquals(ErrorCliente.EMAIL_O_DNI_DUPLICADO, errorDe(servicio.alta(
                    new DatosCliente("Otro", DNI_2, "jaime@example.com", null))));
        }

        @Test
        void dniDuplicadoDevuelveMotivoDuplicado() {
            servicio.alta(datosValidos());
            assertEquals(ErrorCliente.EMAIL_O_DNI_DUPLICADO, errorDe(servicio.alta(
                    new DatosCliente("Otro", DNI_1, "otro@example.com", null))));
        }
    }

    @Nested
    @DisplayName("modificar")
    class Modificar {

        @Test
        void modificaExistente() {
            int id = servicio.alta(datosValidos()).orElseThrow().getIdCliente();

            Result<Cliente, ErrorCliente> r = servicio.modificar(id,
                    new DatosCliente("Jaime R.", DNI_1, "jaime@example.com", "699999999"));

            assertEquals("Jaime R.", r.orElseThrow().getNombre());
            assertEquals("699999999", r.orElseThrow().getTelefono());
        }

        @Test
        void inexistenteDevuelveNoEncontrado() {
            assertEquals(ErrorCliente.NO_ENCONTRADO, errorDe(servicio.modificar(999, datosValidos())));
        }
    }

    @Nested
    @DisplayName("buscarPorDni")
    class BuscarPorDni {

        @Test
        void encuentraPorDniExacto() {
            servicio.alta(datosValidos());
            assertTrue(servicio.buscarPorDni(DNI_1).isPresent());
        }

        @Test
        void encuentraAunqueEnMinusculas() {
            servicio.alta(datosValidos());
            assertTrue(servicio.buscarPorDni(DNI_1.toLowerCase()).isPresent());
        }

        @Test
        void inexistenteDevuelveEmpty() {
            assertTrue(servicio.buscarPorDni(DNI_2).isEmpty());
        }
    }

    @Nested
    @DisplayName("buscarPorNombre")
    class BuscarPorNombre {

        @Test
        void encuentraPorFragmento() {
            servicio.alta(datosValidos());
            assertEquals(1, servicio.buscarPorNombre("Rey").size());
        }

        @Test
        void textoEnBlancoDevuelveListaVacia() {
            servicio.alta(datosValidos());
            assertTrue(servicio.buscarPorNombre("   ").isEmpty());
            assertTrue(servicio.buscarPorNombre(null).isEmpty());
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
