package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Prueba de los tres métodos nuevos del ProductoDAO:
// listarConStockBajo, actualizarStock y contarTotalProductos.
@Slf4j
public class PruebaStockBajo {

    public static void main() {
        ProductoRepository repo = new JdbcProductoRepository();

        log.info("Total de productos en la tienda: {}", repo.contarTotalProductos());

        int umbral = Teclado.pedirEntero("Umbral de stock: ", 0);
        List<Producto> bajos = repo.listarConStockBajo(umbral);
        if (bajos.isEmpty()) {
            log.info("[OK] Ningún producto por debajo de {}.", umbral);
        } else {
            log.warn("=== {} productos con stock < {} ===", bajos.size(), umbral);
            bajos.forEach(p -> log.info("{}", p));
        }

        int id = Teclado.pedirEntero("Id a reponer: ");
        int nuevoStock = Teclado.pedirEntero("Nuevo stock: ", 0);
        if (repo.actualizarStock(id, nuevoStock)) {
            log.info("[OK] Stock del producto {} actualizado a {}: {}",
                    id, nuevoStock, repo.buscarPorId(id));
        } else {
            log.warn("[!] No se pudo actualizar el stock del producto {}.", id);
        }
    }
}
