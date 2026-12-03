package com.cursojava.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Prestamo {
    private int idPrestamo;
    private int idLibro;
    private int idUsuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private String tituloLibro;
    private String nombreUsuario;

    public Prestamo(
            int idPrestamo,
            int idLibro,
            int idUsuario,
            LocalDate fechaPrestamo,
            LocalDate fechaDevolucion) {
        this(idPrestamo, idLibro, idUsuario, fechaPrestamo, fechaDevolucion, null, null);
    }
}
