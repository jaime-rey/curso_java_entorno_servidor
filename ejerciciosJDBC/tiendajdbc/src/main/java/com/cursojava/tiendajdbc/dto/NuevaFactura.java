package com.cursojava.tiendajdbc.dto;

import java.util.List;

// Lo que llega para crear una factura: a quién y qué comprar. El precio y el IVA
// NO vienen aquí: se copian del producto en el momento de la venta, dentro del
// servicio. Es ese servicio quien conoce las reglas, no el que rellena los datos.
public record NuevaFactura(int idCliente, List<NuevaLinea> lineas) {

    public record NuevaLinea(int idProducto, int cantidad) {}
}
