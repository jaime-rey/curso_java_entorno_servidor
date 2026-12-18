package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.dao.ProductoDAO;
import com.cursojava.tiendajdbc.modelo.Producto;
import utils.Teclado;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PruebaBuscarNombreDAO {

    public static void main() {
        ProductoDAO dao = new ProductoDAO();
        String texto = Teclado.pedirTexto("Texto a buscar: ");
        List<Producto> encontrados = dao.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            log.warn("[!] Ningún producto contiene \"{}\".", texto);
            return;
        }
        log.info("=== Encontrados {} ===", encontrados.size());
        encontrados.forEach(p -> log.info("{}", p));
    }
}
