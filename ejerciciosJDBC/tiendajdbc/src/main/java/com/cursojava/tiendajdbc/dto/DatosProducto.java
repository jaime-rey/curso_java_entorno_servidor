package com.cursojava.tiendajdbc.dto;

import com.cursojava.tiendajdbc.modelo.Iva;
import java.math.BigDecimal;

// Lo que el usuario rellena para dar de alta o modificar un producto.
// No tiene id a propósito: el id lo decide la BD en el alta y viene por
// parámetro aparte en modificar.
public record DatosProducto(String nombre, BigDecimal precio, int stock, BigDecimal tipoIva) {

    // Sobrecarga: el IVA por omisión es el general (21%). Útil en tests y en
    // pruebas sueltas que no quieren pensar en impuestos.
    public DatosProducto(String nombre, BigDecimal precio, int stock) {
        this(nombre, precio, stock, Iva.GENERAL);
    }
}
