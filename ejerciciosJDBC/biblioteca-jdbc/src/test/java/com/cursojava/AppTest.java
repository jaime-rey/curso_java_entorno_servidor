package com.cursojava;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest extends BibliotecaTestSupport {

    @Test
    void mainPrintsGreeting() {
        String output = ejecutarConConsola("", () -> App.main(new String[0]));

        assertEquals("Hello World!" + System.lineSeparator(), output);
    }
}
