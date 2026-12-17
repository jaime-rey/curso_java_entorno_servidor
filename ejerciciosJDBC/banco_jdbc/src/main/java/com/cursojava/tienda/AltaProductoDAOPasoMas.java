package com.cursojava.tienda;

import com.cursojava.tienda.dao.ProductoDAO;
import com.cursojava.tienda.modelo.Producto;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 2 · Un paso más: alta con validación en el teclado y relectura desde MySQL
@Slf4j
public class AltaProductoDAOPasoMas {

    private AltaProductoDAOPasoMas() {
    }

    public static void main() {
        ProductoDAO dao = new ProductoDAO();

        String nombre = Teclado.pedirTexto("Nombre: ");
        double precio = Teclado.pedirDecimalPositivo("Precio: ");
        int stock = Teclado.pedirEntero("Stock: ", 0);

        Producto nuevo = new Producto(nombre, precio, stock);
        if (!dao.insertar(nuevo)) {
            log.warn("[!] No se ha podido guardar.");
            log.info("Productos en la tienda: {}", dao.listarTodos().size());
            return;
        }
        log.info("[OK] Guardado con el número {}: {}", nuevo.getIdProducto(), nuevo);

        // Releemos de MySQL para comprobar que lo que hay en BD coincide con el objeto
        Producto leido = dao.buscarPorId(nuevo.getIdProducto());
        log.info("Leído de MySQL: {}", leido);

        log.info("Productos en la tienda: {}", dao.listarTodos().size());
    }
}
