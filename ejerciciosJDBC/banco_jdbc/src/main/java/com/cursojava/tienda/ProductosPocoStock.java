// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;

// La lista de objetos
import java.util.ArrayList;

// Práctica 3: reutilizamos el método de MapeoProductosJDBC desde OTRA clase
public class ProductosPocoStock {

    public static void main() {
        // NombreDeLaClase.metodo(): el método es static, así que se llama con el nombre de su clase
        ArrayList<Producto> catalogo = MapeoProductosJDBC.obtenerTodosLosProductos();

        System.out.println("=== PRODUCTOS CON MENOS DE 20 UNIDADES ===");

        // Contador de los que cumplen la condición
        int contador = 0;
        // Un paso más: dos «huchas» para el pedido de reposición
        int unidadesPedido = 0;
        double costePedido = 0;

        for (Producto p : catalogo) {
            // El filtro lo hace Java, con un if, sobre los objetos de la lista
            if (p.getStock() < 20) {
                System.out.println(p);
                contador++;

                // a) Unidades que faltan para llegar a 20
                int faltan = 20 - p.getStock();
                System.out.println("   -> Hay que pedir " + faltan + " unidades.");

                // b) Sumamos las unidades al pedido
                unidadesPedido = unidadesPedido + faltan;
                // c) Y lo que cuestan: precio por unidades que faltan
                costePedido = costePedido + p.getPrecio() * faltan;
            }
        }

        System.out.println("Productos con poco stock: " + contador);
        // b) y c) El resumen del pedido
        System.out.println("Unidades a pedir: " + unidadesPedido);
        System.out.println("Coste del pedido: " + String.format("%.2f", costePedido) + " €");
    }
}
