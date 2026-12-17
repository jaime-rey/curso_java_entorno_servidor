package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.dao.ProductoDAO;
import com.cursojava.tiendajdbc.modelo.Producto;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

// Prueba de los métodos de LECTURA del DAO: listarTodos y buscarPorId.
@Slf4j
public class PruebaListarDAO {

    public static void main() {
        ProductoDAO dao = new ProductoDAO();

        List<Producto> catalogo = dao.listarTodos();
        log.info("=== CATÁLOGO ({} productos) ===", catalogo.size());
        for (Producto p : catalogo) {
            log.info("{}", p);
        }

        Producto monitor = dao.buscarPorId(3);
        if (monitor != null) {
            log.info("Producto 3: {}", monitor.getNombre());
        }

        Producto fantasma = dao.buscarPorId(99);
        if (fantasma == null) {
            log.warn("[!] El producto 99 no existe.");
        }
    }
}
