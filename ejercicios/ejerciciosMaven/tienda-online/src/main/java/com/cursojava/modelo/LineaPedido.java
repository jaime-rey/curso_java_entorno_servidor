package com.cursojava.modelo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LineaPedido {

    private final Producto producto;
    private final int cantidad;

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }
}
