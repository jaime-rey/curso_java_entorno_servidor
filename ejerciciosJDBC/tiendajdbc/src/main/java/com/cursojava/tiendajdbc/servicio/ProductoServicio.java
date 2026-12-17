package com.cursojava.tiendajdbc.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import com.cursojava.tiendajdbc.dao.ProductoDAO;
import com.cursojava.tiendajdbc.modelo.Producto;

public class ProductoServicio {
    private static final BigDecimal CIEN = new BigDecimal("100");
    private final ProductoDAO dao;

    public ProductoServicio(ProductoDAO dao) {
        this.dao = dao;
    }

    public Optional<Producto> subirPrecio(int id, BigDecimal porcentaje) {
        var producto = dao.buscarPorId(id);
        if (producto == null) {
            return Optional.empty();
        }
        BigDecimal multiplicador = BigDecimal.ONE
                .add(porcentaje.divide(CIEN, 10, RoundingMode.HALF_UP));
        BigDecimal nuevo = producto.getPrecio()
                .multiply(multiplicador)
                .setScale(2, RoundingMode.HALF_UP);
        producto.setPrecio(nuevo);
        return dao.actualizar(producto) ? Optional.of(producto) : Optional.empty();
    }

}
