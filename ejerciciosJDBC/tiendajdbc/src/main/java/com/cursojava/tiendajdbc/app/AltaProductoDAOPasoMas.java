package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import java.math.BigDecimal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 2 · Un paso más: la validación la hace el Teclado (precio > 0, stock >= 0).
// Así nunca llega un valor inválido al DAO. Al final: releemos y mostramos el total de productos.
@Slf4j
public class AltaProductoDAOPasoMas {

    public static void main() {
        String nombre = Teclado.pedirTexto("Nombre: ");
        BigDecimal precio = Teclado.pedirBigDecimalPositivo("Precio: ");
        int stock = Teclado.pedirEntero("Stock: ", 0);

        Producto nuevo = new Producto(nombre, precio, stock);
        ProductoRepository repo = new JdbcProductoRepository();
        if (!repo.insertar(nuevo)) {
            log.warn("[!] No se ha podido guardar.");
            return;
        }
        log.info("[OK] Guardado con el número {}: {}", nuevo.getIdProducto(), nuevo);

        Producto releido = repo.buscarPorId(nuevo.getIdProducto());
        log.info("Leído de MySQL: {}", releido);

        List<Producto> catalogo = repo.listarTodos();
        log.info("Productos en la tienda: {}", catalogo.size());
    }
}
