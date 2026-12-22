package com.cursojava.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// Simula el teclado: lo que se escribe en "teclas" es lo que lee TecladoUtils
class TecladoUtilsTest {

    private static final InputStream ENTRADA_REAL = System.in;
    private static PipedOutputStream teclas;

    // Antes de usar TecladoUtils por primera vez, porque su Scanner se crea una sola vez
    @BeforeAll
    static void conectarTecladoFalso() throws IOException {
        teclas = new PipedOutputStream();
        System.setIn(new PipedInputStream(teclas));
    }

    @AfterAll
    static void devolverTecladoReal() {
        System.setIn(ENTRADA_REAL);
    }

    private static void teclear(String texto) throws IOException {
        teclas.write(texto.getBytes(System.getProperty("stdin.encoding", "UTF-8")));
        teclas.flush();
    }

    @Test
    void leerEnteroRepiteSiSeEscribenLetras() throws IOException {
        teclear("hola\n\n25\n");
        assertEquals(25, TecladoUtils.leerEnteroSeguro("Número: "));
    }

    @Test
    void leerDecimalAceptaComaYRechazaNegativos() throws IOException {
        teclear("abc\n-3\n31,50\n");
        assertEquals(31.50, TecladoUtils.leerDecimalSeguro("Precio: "), 0.001);
    }

    @Test
    void leerStringNoDejaUnTextoVacio() throws IOException {
        teclear("\n   \nClean Code\n");
        assertEquals("Clean Code", TecladoUtils.leerStringSeguro("Título: "));
    }
}
