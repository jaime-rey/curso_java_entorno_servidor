package com.cursojava.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cursojava.modelo.Socio;

class SocioDAOTest {

    private final SocioDAO dao = new SocioDAO();

    // Cada test empieza con los 3 socios del script
    @BeforeEach
    void prepararBase() throws SQLException {
        BaseDatosPrueba.reiniciar();
    }

    @Test
    void insertarGuardaElSocioYPoneSuNumeroEnElObjeto() {
        Socio nuevo = new Socio("Diego Núñez", "diego@correo.es", "Huelva");

        assertTrue(dao.insertar(nuevo));
        assertEquals(4, nuevo.getIdSocio());
        assertEquals(nuevo.toString(), dao.buscarPorId(4).toString());
    }

    @Test
    void insertarUnEmailRepetidoDevuelveFalse() {
        assertFalse(dao.insertar(new Socio("Otro Socio", "laura@correo.es", "Sevilla")));
        assertEquals(3, dao.listarTodos().size());
    }

    @Test
    void buscarPorIdDevuelveNullSiNoExiste() {
        assertEquals("Pedro Ramos", dao.buscarPorId(2).getNombre());
        assertNull(dao.buscarPorId(99));
    }
}
