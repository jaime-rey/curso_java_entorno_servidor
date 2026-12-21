package com.cursojava.tiendajdbc.modelo;

// Datos fiscales del emisor (la tienda). Obligatorios por ley en toda factura
// junto con los del receptor. De momento constantes; cuando crezca, se mueve
// a un tienda.properties cargado al arrancar.
public final class Empresa {

    private Empresa() {}

    public static final String NOMBRE    = "TiendaJDBC S.L.";
    public static final String CIF       = "B12345674";
    public static final String DIRECCION = "C/ Mayor 12";
    public static final String CP        = "28001";
    public static final String CIUDAD    = "Madrid";
    public static final String EMAIL     = "facturacion@tiendajdbc.es";
}
