package com.cursojava.tiendajdbc.modelo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// El cliente de la tienda. DNI/NIE obligatorio por normativa de facturación.
// El teléfono puede faltar (NULL en la BD).
@Getter
@Setter
@ToString
@AllArgsConstructor
public class Cliente {

    private int idCliente;
    private String nombre;
    private String dni;
    private String email;
    private String telefono;

    // Cliente nuevo: todavía no tiene id (lo pondrá MySQL al insertar).
    public Cliente(String nombre, String dni, String email, String telefono) {
        this(0, nombre, dni, email, telefono);
    }
}
