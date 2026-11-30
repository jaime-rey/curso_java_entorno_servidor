package dev.jaimerey;

public class ConversorTemperatura {

    public double celsiusAFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32.0;
    }

    public static void main() {
        ConversorTemperatura conv = new ConversorTemperatura();
        System.out.println("20 grados Celsius equivalen a "
                + conv.celsiusAFahrenheit(20.0) + " grados Fahrenheit.");
    }
}
