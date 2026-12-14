// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;

// La lista de objetos y la utilidad para ordenarla
import java.util.ArrayList;
import java.util.Collections;

public class AnalisisCatalogoJava {

    public static void main() {
        // Traemos el catálogo de MySQL: después ya no hace falta la base de datos
        ArrayList<Producto> catalogo = MapeoProductosJDBC.obtenerTodosLosProductos();

        // Ordenamos del más caro al más barato (lambda: compara dos precios)
        Collections.sort(catalogo, (a, b) -> Double.compare(b.getPrecio(), a.getPrecio()));

        System.out.println("=== CATÁLOGO DEL MÁS CARO AL MÁS BARATO ===");
        for (Producto p : catalogo) {
            System.out.println(p);
        }

        // Buscamos el que tiene menos stock (sin MySQL: solo Java)
        if (!catalogo.isEmpty()) {
            Producto menorStock = catalogo.get(0);
            for (Producto p : catalogo) {
                if (p.getStock() < menorStock.getStock()) {
                    menorStock = p;
                }
            }
            System.out.println("Menos stock: " + menorStock.getNombre()
                    + " (" + menorStock.getStock() + " unidades)");
        }
    }
}
