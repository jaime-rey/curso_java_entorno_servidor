package com.cursojava.tienda;

import com.cursojava.tienda.dao.ProductoDAO;
import com.cursojava.tienda.modelo.Producto;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 2: alta de un producto por teclado
@Slf4j
public class AltaProductoDAO {

    private AltaProductoDAO() {
    }

    public static void main() {
        ProductoDAO dao = new ProductoDAO();

        String nombre = Teclado.pedirTexto("Nombre: ");
        double precio = Teclado.pedirDecimal("Precio: ");
        int stock = Teclado.pedirEntero("Stock: ");

        Producto nuevo = new Producto(nombre, precio, stock);
        if (dao.insertar(nuevo)) {
            log.info("[OK] Guardado con el número {}: {}", nuevo.getIdProducto(), nuevo);
        } else {
            log.warn("[!] No se ha podido guardar.");
        }
    }
}
