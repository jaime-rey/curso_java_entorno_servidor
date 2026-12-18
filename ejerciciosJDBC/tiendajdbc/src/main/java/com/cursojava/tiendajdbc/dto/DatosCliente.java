package com.cursojava.tiendajdbc.dto;

// Lo que el usuario rellena para dar de alta o modificar un cliente.
// telefono puede ser null (y cadenas en blanco se normalizan a null en
// el servicio).
public record DatosCliente(String nombre, String email, String telefono) {
}
