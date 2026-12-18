package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

@Slf4j
public class PruebaBuscarNombreDAOPasoMas {

    public static void main() {
        ProductoRepository repo = new JdbcProductoRepository();
        do {
            String texto = Teclado.pedirTexto("Texto a buscar: ");
            List<Producto> encontrados = repo.buscarPorNombre(texto);
            if (encontrados.isEmpty()) {
                log.warn("[!] Ningún producto contiene \"{}\".", texto);
            } else {
                log.info("=== Encontrados {} ===", encontrados.size());
                encontrados.forEach(p -> log.info("{}", p));
                int stockTotal = encontrados.stream().mapToInt(Producto::getStock).sum();
                log.info("Stock total de los encontrados: {}", stockTotal);
            }
        } while (Teclado.pedirSiNo("¿Otra búsqueda? (S/N): "));
        log.info("[OK] ¡Hasta pronto!");
    }
}
