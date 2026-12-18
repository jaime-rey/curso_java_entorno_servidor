package com.cursojava.tiendajdbc.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;

public class ProductoServicio {
    private static final BigDecimal CIEN = new BigDecimal("100");
    private final ProductoRepository repo;

    public ProductoServicio(ProductoRepository repo) {
        this.repo = repo;
    }

    public Optional<Producto> subirPrecio(int id, BigDecimal porcentaje) {
        var producto = repo.buscarPorId(id);
        if (producto == null) {
            return Optional.empty();
        }
        BigDecimal multiplicador = BigDecimal.ONE
                .add(porcentaje.divide(CIEN, 10, RoundingMode.HALF_UP));
        BigDecimal nuevo = producto.getPrecio()
                .multiply(multiplicador)
                .setScale(2, RoundingMode.HALF_UP);
        producto.setPrecio(nuevo);
        return repo.actualizar(producto) ? Optional.of(producto) : Optional.empty();
    }
}
