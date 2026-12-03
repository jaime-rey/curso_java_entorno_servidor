package com.cursojava.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Usuario {
    private int idUsuario;
    private String nombre;
    private String email;
}
