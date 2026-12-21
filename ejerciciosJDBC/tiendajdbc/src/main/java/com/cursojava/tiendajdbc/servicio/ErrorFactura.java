package com.cursojava.tiendajdbc.servicio;

public enum ErrorFactura {
    DATOS_NULOS("Datos nulos"),
    SIN_LINEAS("La factura no tiene líneas"),
    CANTIDAD_INVALIDA("Cantidad inválida (debe ser > 0)"),
    CLIENTE_NO_ENCONTRADO("No existe ningún cliente con ese id"),
    PRODUCTO_NO_ENCONTRADO("No existe algún producto de las líneas"),
    SIN_STOCK("Alguna línea no tiene stock suficiente"),
    NO_ENCONTRADA("No existe ninguna factura con ese id");

    private final String mensaje;

    ErrorFactura(String mensaje) {
        this.mensaje = mensaje;
    }

    public String mensaje() {
        return mensaje;
    }
}
