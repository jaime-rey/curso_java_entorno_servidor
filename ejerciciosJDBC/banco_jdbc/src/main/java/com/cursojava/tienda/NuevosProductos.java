// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.InsertarConIdGenerado;
import com.cursojava.tienda.dao.MapeoProductosJDBC;
import com.cursojava.tienda.modelo.Producto;

// Práctica 5: insertar dos productos y ver qué número le toca a cada uno
public class NuevosProductos {

    public static void main() {
        // Dos productos nuevos: los dos empiezan con el número 0
        Producto webcam = new Producto("Webcam Full HD", 49.90, 12);
        Producto alfombrilla = new Producto("Alfombrilla Gaming XL", 18.50, 25);

        // Usamos el método de InsertarConIdGenerado (es static: con el nombre de la clase)
        InsertarConIdGenerado.insertarProducto(webcam);
        InsertarConIdGenerado.insertarProducto(alfombrilla);

        // Cada objeto tiene ya dentro el número que le ha dado MySQL
        System.out.println("Insertado: " + webcam);
        System.out.println("Insertado: " + alfombrilla);

        // Y ahora el catálogo tiene 2 productos más
        System.out.println("Productos en la tienda: "
                + MapeoProductosJDBC.obtenerTodosLosProductos().size());

        // ===== UN PASO MÁS =====
        // a) Buscamos la webcam en MySQL con el número que ha guardado el objeto
        Producto leida = MapeoProductosJDBC.buscarPorId(webcam.getIdProducto());
        System.out.println("Leída de MySQL: " + leida);

        // b) ¿Cuánto vale la mercancía que acaba de entrar?
        double valorNuevo = webcam.getPrecio() * webcam.getStock()
                + alfombrilla.getPrecio() * alfombrilla.getStock();
        System.out.println("Valor de lo que ha entrado: " + String.format("%.2f", valorNuevo) + " €");

        // c) ¿Y el de toda la tienda? Recorremos la lista completa
        double valorTotal = 0;
        for (Producto p : MapeoProductosJDBC.obtenerTodosLosProductos()) {
            valorTotal = valorTotal + p.getPrecio() * p.getStock();
        }
        System.out.println("Valor de toda la tienda: " + String.format("%.2f", valorTotal) + " €");
    }
}
