// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda;

import com.cursojava.tienda.dao.InsertarConIdGenerado;
import com.cursojava.tienda.modelo.Producto;

// Para leer lo que escribe el usuario por teclado
import java.util.Scanner;

public class InsertarYMostrarId {

    public static void main() {
        try (Scanner teclado = new Scanner(System.in)) {
            // Primero el nombre (nextLine() lee la línea entera, con espacios)
            System.out.print("Nombre del producto: ");
            String nombre = teclado.nextLine();
            System.out.print("Precio (€): ");
            double precio = teclado.nextDouble();
            System.out.print("Stock: ");
            int stock = teclado.nextInt();

            // Constructor sin id: el número lo pondrá MySQL
            Producto nuevo = new Producto(nombre, precio, stock);
            if (InsertarConIdGenerado.insertarProducto(nuevo)) {
                System.out.println("Insertado: " + nuevo);
            }
        }
    }
}
