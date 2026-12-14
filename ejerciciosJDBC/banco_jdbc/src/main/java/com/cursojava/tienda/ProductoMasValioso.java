// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;

// La lista de objetos
import java.util.ArrayList;

public class ProductoMasValioso {

    public static void main() {
        ArrayList<Producto> catalogo = MapeoProductosJDBC.obtenerTodosLosProductos();

        // Guardamos el que lleva el valor más alto hasta ahora
        Producto masValioso = null;
        double valorMaximo = 0;

        System.out.println("=== VALOR EN ALMACÉN DE CADA PRODUCTO ===");
        for (Producto p : catalogo) {
            // Valor en almacén = precio × stock
            double valor = p.getPrecio() * p.getStock();
            System.out.println(p.getNombre() + ": " + String.format("%.2f", valor) + " €");

            if (masValioso == null || valor > valorMaximo) {
                masValioso = p;
                valorMaximo = valor;
            }
        }

        if (masValioso != null) {
            System.out.println("El más valioso: " + masValioso.getNombre()
                    + " con " + String.format("%.2f", valorMaximo) + " €");
        }
    }
}
