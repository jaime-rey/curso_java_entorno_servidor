// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda.modelo;

import com.cursojava.tienda.servicio.ServicioPrecios;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// Producto es un POJO: una clase normal de Java, con atributos privados y sin nada de JDBC.
// Lombok genera por nosotros los getters, los setters, el constructor con todos los campos
// y el toString().
// El molde de una fila de la tabla producto: un atributo por cada columna
@Getter
@Setter
@ToString
@AllArgsConstructor
public class Producto {

    // ATRIBUTOS: uno por cada columna de la tabla (private = solo se tocan desde aquí)
    // La columna id_producto
    private int idProducto;
    // La columna nombre
    private String nombre;
    // La columna precio
    private double precio;
    // La columna stock
    private int stock;

    // CONSTRUCTOR 2, sin el id: para un producto NUEVO que todavía no está en MySQL.
    // Lombok solo genera el constructor con todos los campos (el que lleva el id),
    // así que este lo escribimos a mano. Su número será 0 hasta que MySQL le ponga uno
    public Producto(String nombre, double precio, int stock) {
        this(0, nombre, precio, stock);
    }
}
