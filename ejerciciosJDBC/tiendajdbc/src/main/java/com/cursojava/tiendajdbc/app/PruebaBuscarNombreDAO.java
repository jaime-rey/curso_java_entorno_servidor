package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import utils.Teclado;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PruebaBuscarNombreDAO {

    public static void main() {
        ProductoRepository repo = new JdbcProductoRepository();
        String texto = Teclado.pedirTexto("Texto a buscar: ");
        List<Producto> encontrados = repo.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            log.warn("[!] Ningún producto contiene \"{}\".", texto);
            return;
        }
        log.info("=== Encontrados {} ===", encontrados.size());
        encontrados.forEach(p -> log.info("{}", p));
    }
}
