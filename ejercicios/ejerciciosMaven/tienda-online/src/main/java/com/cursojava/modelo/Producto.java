package com.cursojava.modelo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Producto {

    private final String codigo;
    private final String nombre;
    private final double precio;
    private int stock;

    public boolean hayStock(int cantidad) {
        return stock >= cantidad;
    }

    public void descontarStock(int cantidad) {
        if (!hayStock(cantidad)) {
            throw new IllegalArgumentException("No hay stock suficiente de " + nombre);
        }
        stock -= cantidad;
    }

    public double calcularPrecioConIva() {
        return precio * 1.21;
    }

    public boolean esCaro() {
        return precio > 100;
    }

}
