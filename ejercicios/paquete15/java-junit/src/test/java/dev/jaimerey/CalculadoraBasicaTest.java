package dev.jaimerey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class CalculadoraBasicaTest {

    @Test
    void testSum() {
        CalculadoraBasica calc = new CalculadoraBasica();
        assertEquals(10, calc.sumar(4, 6));
    }

    @Test
    void testDescuento() {
        CalculadoraBasica calc = new CalculadoraBasica();
        assertEquals(90.0, calc.aplicarDescuento(100.0, 10.0));
    }

    @Test
    void testDivisionEntreCero() {
        CalculadoraBasica calc = new CalculadoraBasica();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calc.dividir(10, 0));
        assertEquals("No se puede dividir entre cero.", error.getMessage());
    }
}
