
package com.cursojava.tienda;

import com.cursojava.tienda.dao.ProductoDAO;
import com.cursojava.tienda.modelo.Producto;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

// Práctica 1: probar los dos métodos de LECTURA del DAO
@Slf4j
public class PruebaListarDAO {

    private PruebaListarDAO() {
        // Constructor privado para evitar instanciación
    }

    public static void main() {
        // Creamos el DAO (el «encargado del almacén»)
        ProductoDAO dao = new ProductoDAO();

        // 1) Todos los productos
        List<Producto> catalogo = dao.listarTodos();
        log.info("=== CATÁLOGO ({} productos) ===", catalogo.size());
        for (Producto p : catalogo) {
            log.info("{}", p);
        }

        // 2) Uno que existe
        Producto monitor = dao.buscarPorId(3);
        if (monitor != null) {
            log.info("Producto 3: {}", monitor.getNombre());
        }

        // 3) Uno que NO existe: el DAO devuelve null
        Producto noExiste = dao.buscarPorId(99);
        if (noExiste == null) {
            log.warn("[!] El producto 99 no existe.");
        }
    }
}
