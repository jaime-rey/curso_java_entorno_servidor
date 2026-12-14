// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;
import com.cursojava.tienda.servicio.ServicioPrecios;

// Para leer lo que se escribe por teclado
import java.util.Scanner;

// Práctica 4: buscar un producto por su número, comprobando el null
public class BuscarProducto {

    public static void main() {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Número del producto: ");
            int id = sc.nextInt();

            // Pedimos el objeto al método de MapeoProductosJDBC
            Producto p = MapeoProductosJDBC.buscarPorId(id);

            // Si no existe, el método devuelve null: hay que comprobarlo ANTES de usar el objeto
            if (p == null) {
                System.out.println("[!] No existe ningún producto con el número " + id + ".");
            } else {
                System.out.println(p);
                System.out.println("Precio con IVA: "
                        + String.format("%.2f", ServicioPrecios.precioConIva(p.getPrecio())) + " €");

                // ===== UN PASO MÁS: solo preguntamos si el producto existe =====
                // a) ¿Cuántas quiere comprar?
                System.out.print("¿Cuántas unidades quieres? ");
                int unidades = sc.nextInt();

                // b) Comprobamos con el getter si hay bastantes
                if (unidades <= p.getStock()) {
                    // c) Total: precio con IVA por unidades
                    double total = ServicioPrecios.precioConIva(p.getPrecio()) * unidades;
                    System.out.println("[OK] Total a pagar: " + String.format("%.2f", total) + " €");
                } else {
                    // b) No hay bastantes: avisamos con las que quedan
                    System.out.println("[!] Solo quedan " + p.getStock() + " unidades.");
                }
            }
        }
    }
}
