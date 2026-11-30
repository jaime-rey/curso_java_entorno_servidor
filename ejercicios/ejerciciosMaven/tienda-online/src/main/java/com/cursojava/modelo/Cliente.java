package com.cursojava.modelo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Cliente {

    private final String nombre;
    private final String email;
    private final String telefono;
}
