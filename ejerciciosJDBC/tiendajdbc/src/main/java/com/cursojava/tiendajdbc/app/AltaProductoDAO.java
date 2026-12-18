package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 2: alta de un producto desde consola (sin validaciones de rango).
@Slf4j
public class AltaProductoDAO {

    public static void main() {
        String nombre = Teclado.pedirTexto("Nombre: ");
        BigDecimal precio = Teclado.pedirBigDecimal("Precio: ");
        int stock = Teclado.pedirEntero("Stock: ");

        Producto nuevo = new Producto(nombre, precio, stock);
        ProductoRepository repo = new JdbcProductoRepository();
        if (repo.insertar(nuevo)) {
            log.info("[OK] Guardado con el número {}: {}", nuevo.getIdProducto(), nuevo);
        } else {
            log.warn("[!] No se ha podido guardar.");
        }
    }
}
