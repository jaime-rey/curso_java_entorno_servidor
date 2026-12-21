package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.servicio.ProductoServicio;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 3 · Un paso más: el porcentaje lo elige el usuario.
@Slf4j
public class SubirPrecioDAOPasoMas {

    public static void main() {
        int id = Teclado.pedirEntero("Id del producto a subir: ");
        BigDecimal porcentaje = Teclado.pedirBigDecimalPositivo("Porcentaje de subida (ej. 10): ");

        ProductoServicio servicio = new ProductoServicio(new JdbcProductoRepository());
        servicio.subirPrecio(id, porcentaje).match(
                p -> log.info("[OK] Precio actualizado: {}", p),
                error -> log.warn("[X] {}", error.mensaje()));
    }
}
