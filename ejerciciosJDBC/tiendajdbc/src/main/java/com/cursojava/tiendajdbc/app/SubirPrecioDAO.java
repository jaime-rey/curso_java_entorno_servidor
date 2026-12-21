package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.servicio.ProductoServicio;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 3: subir un 10% fijo el precio de un producto elegido por el usuario.
@Slf4j
public class SubirPrecioDAO {

    private static final BigDecimal PORCENTAJE = new BigDecimal("10");

    public static void main() {
        int id = Teclado.pedirEntero("Id del producto a subir: ");

        ProductoServicio servicio = new ProductoServicio(new JdbcProductoRepository());
        servicio.subirPrecio(id, PORCENTAJE).match(
                p -> log.info("[OK] Precio actualizado: {}", p),
                error -> log.warn("[X] {}", error.mensaje()));
    }
}
