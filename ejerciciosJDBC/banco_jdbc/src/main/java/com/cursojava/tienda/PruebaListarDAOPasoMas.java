package com.cursojava.tienda;

import com.cursojava.tienda.dao.ProductoDAO;
import com.cursojava.tienda.modelo.Producto;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Práctica 1 · Un paso más: varias búsquedas de golpe + precio medio del catálogo
@Slf4j
public class PruebaListarDAOPasoMas {

    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private PruebaListarDAOPasoMas() {
    }

    public static void main() {
        ProductoDAO dao = new ProductoDAO();

        // a) Buscar varios productos de golpe (una sola consulta a MySQL)
        log.info("=== BUSCAR VARIOS ===");
        List<Integer> ids = Arrays.asList(1, 3, 99);
        Map<Integer, Producto> encontrados = dao.buscarPorIds(ids);

        for (Integer id : ids) {
            Producto p = encontrados.get(id);
            if (p != null) {
                log.info("[OK] {}", p);
            } else {
                log.warn("[!] El {} no existe.", id);
            }
        }

        // b) Cuántos hemos encontrado
        log.info("Encontrados: {} de {}", encontrados.size(), ids.size());

        // c) Precio medio del catálogo
        List<Producto> catalogo = dao.listarTodos();
        double medio = catalogo.stream()
                .mapToDouble(Producto::getPrecio)
                .average()
                .orElse(0);
        log.info("Precio medio: {} €", String.format(ES, "%.2f", medio));
    }
}
