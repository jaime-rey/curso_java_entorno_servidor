package com.cursojava.tiendajdbc.servicio;

public enum ErrorProducto {
    DATOS_NULOS("Datos nulos"),
    NOMBRE_VACIO("El nombre no puede estar vacío"),
    PRECIO_INVALIDO("El precio debe ser mayor que 0"),
    STOCK_NEGATIVO("El stock no puede ser negativo"),
    TIPO_IVA_INVALIDO("Tipo de IVA no reconocido (válidos: 0, 4, 10, 21)"),
    UNIDADES_INVALIDAS("Las unidades a reponer deben ser > 0"),
    PORCENTAJE_INVALIDO("El porcentaje debe ser > 0"),
    NO_ENCONTRADO("No existe ningún producto con ese id"),
    NO_SE_PUDO_GUARDAR("No se ha podido guardar en la BD");

    private final String mensaje;

    ErrorProducto(String mensaje) {
        this.mensaje = mensaje;
    }

    public String mensaje() {
        return mensaje;
    }
}
