package com.cursojava.model;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
public class Libro {
    private int idLibro;
    private String titulo;
    private String autor;
    private boolean disponible;
}
