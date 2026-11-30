package dev.jaimerey;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ConversorTemperaturaTest {

    @Test
    void probarConversionVeinteGrados() {
        ConversorTemperatura conv = new ConversorTemperatura();
        assertEquals(68.0, conv.celsiusAFahrenheit(20.0));
    }

    @Test
    void probarConversionCeroGrados() {
        ConversorTemperatura conv = new ConversorTemperatura();
        assertEquals(32.0, conv.celsiusAFahrenheit(0.0));
    }
}
