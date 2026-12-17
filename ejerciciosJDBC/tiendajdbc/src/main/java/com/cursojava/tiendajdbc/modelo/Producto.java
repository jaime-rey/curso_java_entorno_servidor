package com.cursojava.tiendajdbc.modelo;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// POJO: molde de una fila de la tabla producto. Un atributo por columna.
// El precio es BigDecimal, no double: evita los errores de precisión del coma flotante
// (0.1 + 0.2 != 0.3). Se corresponde con DECIMAL(10, 2) en MySQL.
@Getter
@Setter
@ToString
@AllArgsConstructor
public class Producto {

    private int idProducto;
    private String nombre;
    private BigDecimal precio;
    private int stock;

    // CONSTRUCTOR 2, sin id: para un producto NUEVO que todavía no está en MySQL.
    public Producto(String nombre, BigDecimal precio, int stock) {
        this(0, nombre, precio, stock);
    }
}
