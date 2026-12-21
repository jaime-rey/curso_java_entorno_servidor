package com.cursojava.tiendajdbc.modelo;

import java.math.BigDecimal;
import java.util.Set;

// Los tipos de IVA que reconoce la ley en España. Están aquí y no en el servicio
// para que modelo, servicio, app y tests hablen el mismo idioma: "el 21%" es
// Iva.GENERAL en todos los sitios.
public final class Iva {

    private Iva() {}

    public static final BigDecimal GENERAL        = new BigDecimal("21.00");
    public static final BigDecimal REDUCIDO       = new BigDecimal("10.00");
    public static final BigDecimal SUPERREDUCIDO  = new BigDecimal("4.00");
    public static final BigDecimal EXENTO         = new BigDecimal("0.00");

    // compareTo en vez de contains: new BigDecimal("21.0") y new BigDecimal("21.00")
    // no son equals, pero sí compareTo == 0. Lo mismo para 21 sin decimales.
    public static boolean esValido(BigDecimal tipo) {
        if (tipo == null) return false;
        return Set.of(GENERAL, REDUCIDO, SUPERREDUCIDO, EXENTO).stream()
                .anyMatch(t -> t.compareTo(tipo) == 0);
    }
}
