package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

// Práctica 1 · Un paso más: busca varios ids a la vez (1 SELECT con IN) y calcula el precio medio.
@Slf4j
public class PruebaListarDAOPasoMas {

    public static void main() {
        ProductoRepository repo = new JdbcProductoRepository();

        List<Integer> ids = Arrays.asList(1, 3, 99);
        Map<Integer, Producto> encontrados = repo.buscarPorIds(ids);

        log.info("=== BUSCAR VARIOS ===");
        for (Integer id : ids) {
            Producto p = encontrados.get(id);
            if (p != null) {
                log.info("[OK] {}", p);
            } else {
                log.warn("[!] El {} no existe.", id);
            }
        }
        log.info("Encontrados: {} de {}", encontrados.size(), ids.size());

        List<Producto> catalogo = repo.listarTodos();
        BigDecimal media = catalogo.isEmpty()
                ? BigDecimal.ZERO
                : catalogo.stream()
                        .map(Producto::getPrecio)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(catalogo.size()), 2, RoundingMode.HALF_UP);
        log.info(String.format(Locale.forLanguageTag("es-ES"), "Precio medio: %.2f \u20ac", media));
    }
}
