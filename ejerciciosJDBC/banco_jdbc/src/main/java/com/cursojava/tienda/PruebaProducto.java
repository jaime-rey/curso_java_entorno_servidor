// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.modelo.Producto;
import com.cursojava.tienda.servicio.ServicioPrecios;

// La lista de objetos (paso más)
import java.util.ArrayList;
import java.util.List;

// Práctica 2: objetos Producto creados a mano, todavía SIN MySQL
public class PruebaProducto {

    public static void main() {
        // Un producto «leído» de MySQL: lleva su número (constructor 1)
        Producto teclado = new Producto(1, "Teclado Mecánico RGB", 59.95, 15);
        // Un producto nuevo: todavía sin número (constructor 2)
        Producto webcam = new Producto("Webcam Full HD", 49.90, 12);

        // println llama solo a toString()
        System.out.println(teclado);
        System.out.println(webcam);

        // Usamos un getter y el método propio de la clase
        System.out.println("Precio del teclado con IVA: "
                + String.format("%.2f", ServicioPrecios.precioConIva(teclado.getPrecio())) + " €");

        // Cambiamos el stock con un setter y lo volvemos a mostrar
        webcam.setStock(20);
        System.out.println("La webcam ahora tiene " + webcam.getStock() + " unidades.");

        // ===== UN PASO MÁS =====
        // a) Un tercer producto, con su número
        Producto auriculares = new Producto(4, "Auriculares USB Studio", 44.90, 20);

        // a) Una lista vacía de objetos Producto...
        List<Producto> almacen = new ArrayList<>();
        // ...y metemos los tres con add()
        almacen.add(teclado);
        almacen.add(webcam);
        almacen.add(auriculares);

        // b) Recorremos la lista y mostramos cada producto
        System.out.println("=== MI ALMACÉN ===");
        for (Producto p : almacen) {
            System.out.println(p);
        }
        // b) size() dice cuántos objetos hay en la lista
        System.out.println("Productos en la lista: " + almacen.size());

        // c) Valor del almacén: la «hucha» empieza a 0...
        double valor = 0;
        for (Producto p : almacen) {
            // ...y en cada vuelta sumamos precio por unidades
            valor = valor + p.getPrecio() * p.getStock();
        }
        System.out.println("Valor del almacén: " + String.format("%.2f", valor) + " €");
    }
}
