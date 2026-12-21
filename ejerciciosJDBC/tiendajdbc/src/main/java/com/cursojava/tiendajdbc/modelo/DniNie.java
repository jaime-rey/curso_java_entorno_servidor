package com.cursojava.tiendajdbc.modelo;

import java.util.regex.Pattern;

// Validación de DNI (8 dígitos + letra) y NIE (X/Y/Z + 7 dígitos + letra).
// La letra se calcula módulo 23 sobre la tabla oficial del Ministerio del
// Interior. CIF (empresas) queda fuera: tiene otro algoritmo.
public final class DniNie {

    private DniNie() {}

    private static final String LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final Pattern DNI = Pattern.compile("\\d{8}[A-Z]");
    private static final Pattern NIE = Pattern.compile("[XYZ]\\d{7}[A-Z]");

    public static boolean esValido(String dni) {
        if (dni == null) return false;
        String s = dni.trim().toUpperCase();
        if (DNI.matcher(s).matches()) {
            return letraCorrecta(s.substring(0, 8), s.charAt(8));
        }
        if (NIE.matcher(s).matches()) {
            // La primera letra del NIE se convierte en un dígito: X=0, Y=1, Z=2.
            char inicial = s.charAt(0);
            int prefijo = switch (inicial) { case 'X' -> 0; case 'Y' -> 1; case 'Z' -> 2; default -> 0; };
            String numeros = prefijo + s.substring(1, 8);
            return letraCorrecta(numeros, s.charAt(8));
        }
        return false;
    }

    public static String normalizar(String dni) {
        return dni == null ? null : dni.trim().toUpperCase();
    }

    private static boolean letraCorrecta(String numeros, char letraDada) {
        int resto = Integer.parseInt(numeros) % 23;
        return LETRAS.charAt(resto) == letraDada;
    }
}
