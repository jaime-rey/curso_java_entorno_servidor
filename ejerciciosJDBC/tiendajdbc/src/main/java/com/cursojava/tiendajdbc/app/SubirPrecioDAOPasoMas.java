package com.cursojava.tiendajdbc.app;

import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.servicio.ProductoServicio;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Práctica 3 · Un paso más: el porcentaje lo elige el usuario.
@Slf4j
public class SubirPrecioDAOPasoMas {

    public static void main() {
        int id = Teclado.pedirEntero("Id del producto a subir: ");
        BigDecimal porcentaje = Teclado.pedirBigDecimalPositivo("Porcentaje de subida (ej. 10): ");

        ProductoServicio servicio = new ProductoServicio(new JdbcProductoRepository());
        Optional<Producto> resultado = servicio.subirPrecio(id, porcentaje);

        if (resultado.isEmpty()) {
            log.warn("[!] No se ha podido subir el precio (no existe o fallo de BD).");
            return;
        }

        log.info("[OK] Precio actualizado: {}", resultado.get());
    }
}
