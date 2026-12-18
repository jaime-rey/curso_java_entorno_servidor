package com.cursojava.tiendajdbc.dto;

import java.math.BigDecimal;

// Lo que el usuario rellena para dar de alta o modificar un producto.
// No tiene id a propósito: el id lo decide la BD en el alta y viene por
// parámetro aparte en modificar. Reutilizar el mismo DTO en ambas
// operaciones aprovecha que, hoy, los campos coinciden.
public record DatosProducto(String nombre, BigDecimal precio, int stock) {
}
