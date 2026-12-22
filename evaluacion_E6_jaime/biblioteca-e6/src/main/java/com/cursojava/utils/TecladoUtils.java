package com.cursojava.utils;

import java.util.Scanner;

// Clase de utilidad para leer datos por teclado sin que el programa se rompa.
// Sus métodos son static: se usan con TecladoUtils.leerEnteroSeguro(...)
public class TecladoUtils {

    // Un solo Scanner para todo el programa.
    // stdin.encoding es la codificación de la consola: así se leen bien las tildes y la ñ
    private static final Scanner TECLADO = new Scanner(System.in, System.getProperty("stdin.encoding", "UTF-8"));

    // Constructor privado: no hace falta crear objetos de esta clase
    private TecladoUtils() {
    }

    // Pide un número entero y repite si se escriben letras
    public static int leerEnteroSeguro(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(TECLADO.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[X] Escribe un número entero, por ejemplo 25.");
            }
        }
    }

    // Pide un número decimal, con coma o con punto, y repite si no es válido o es negativo
    public static double leerDecimalSeguro(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                // Java solo entiende el punto: se cambia la coma antes de convertir
                double numero = Double.parseDouble(TECLADO.nextLine().trim().replace(',', '.'));
                if (numero >= 0) {
                    return numero;
                }
                System.out.println("[!] No puede ser negativo.");
            } catch (NumberFormatException e) {
                System.out.println("[X] Escribe un número, por ejemplo 19,90.");
            }
        }
    }

    // Pide un texto y repite si se deja vacío
    public static String leerStringSeguro(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = TECLADO.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("[!] No puede quedar vacío.");
        }
    }
}
