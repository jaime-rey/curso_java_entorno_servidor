package com.cursojava.tiendajdbc.servicio;

// Motivos por los que el ClienteServicio puede rechazar un alta o una
// modificación. Cerrado: si aparece un motivo nuevo, se añade aquí y la
// app sabe cómo pintarlo sin tener que adivinar.
public enum ErrorCliente {
    DATOS_NULOS("Datos nulos"),
    NOMBRE_VACIO("El nombre no puede estar vacío"),
    EMAIL_INVALIDO("Email con formato incorrecto"),
    DNI_INVALIDO("DNI/NIE inválido (comprueba formato y letra)"),
    NO_ENCONTRADO("No existe ningún cliente con ese id"),
    EMAIL_O_DNI_DUPLICADO("Email o DNI ya registrados");

    private final String mensaje;

    ErrorCliente(String mensaje) {
        this.mensaje = mensaje;
    }

    public String mensaje() {
        return mensaje;
    }
}
