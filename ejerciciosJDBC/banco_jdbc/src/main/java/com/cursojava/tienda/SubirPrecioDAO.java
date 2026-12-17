package com.cursojava.tienda;

import com.cursojava.tienda.dao.ProductoDAO;
import com.cursojava.tienda.modelo.Producto;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 3: subir un 10 % al precio de un producto
@Slf4j
public class SubirPrecioDAO {

    private static final double SUBIDA = 1.10;

    private SubirPrecioDAO() {
    }

    public static void main() {
        ProductoDAO dao = new ProductoDAO();

        int id = Teclado.pedirEntero("Número del producto: ");
        Producto p = dao.buscarPorId(id);
        if (p == null) {
            log.warn("[!] No existe ningún producto con el número {}.", id);
            return;
        }

        log.info("Antes:   {}", p);
        p.setPrecio(p.getPrecio() * SUBIDA);
        if (!dao.actualizar(p)) {
            log.warn("[!] No se ha podido actualizar.");
            return;
        }

        Producto releido = dao.buscarPorId(id);
        log.info("Después: {}", releido);
    }
}
