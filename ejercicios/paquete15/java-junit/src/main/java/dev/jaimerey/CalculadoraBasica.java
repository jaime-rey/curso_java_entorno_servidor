package dev.jaimerey;

public class CalculadoraBasica {
    public int sumar(int a, int b) {
        // Calcula la suma de ambos y devuelve el resultado entero
        return a + b;
        // Cierra el método sumar
    }

    // Segundo método a probar: recibe un precio y un porcentaje de rebaja, y
    // devuelve el precio final rebajado
    // Recibe el precio original y el % de descuento
    public double aplicarDescuento(double precio, double porcentaje) {
        // Resta al precio original la parte correspondiente al descuento
        return precio - (precio * porcentaje / 100.0);
        // Cierra el método aplicarDescuento
    }

    // Tercer método a probar: divide dos enteros, pero no permite dividir entre
    // cero
    // Recibe el dividendo y el divisor
    public int dividir(int a, int b) {
        // Un divisor 0 no tiene sentido...
        if (b == 0) {
            // ...así que lanzamos una excepción (Día 12)
            throw new IllegalArgumentException("No se puede dividir entre cero.");
        }
        // Devuelve el cociente entero
        return a / b;
        // Cierra el método dividir
    }

    // Método main() opcional para poder seguir ejecutando el programa manualmente
    // de la forma tradicional:
    // Punto de entrada manual del programa
    public static void main(String[] args) {
        // Creamos un objeto de nuestra calculadora
        CalculadoraBasica calc = new CalculadoraBasica();
        // Imprime 10 por consola
        System.out.println("Suma manual: " + calc.sumar(4, 6));
        // Imprime 90.0 por consola
        System.out.println("Precio final manual: "
                + calc.aplicarDescuento(100.0, 10.0));
        // Cierra el método main
    }
}
