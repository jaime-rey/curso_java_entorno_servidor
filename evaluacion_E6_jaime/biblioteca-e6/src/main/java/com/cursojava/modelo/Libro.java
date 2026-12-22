package com.cursojava.modelo;

import java.util.Locale;

// Clase modelo: cada objeto Libro es una fila de la tabla libro
public class Libro {

    // Atributos: uno por cada columna de la tabla
    private int idLibro;
    private String titulo;
    private String autor;
    private double precio;
    private boolean disponible;

    // Constructor completo: para los libros leídos de MySQL
    public Libro(int idLibro, String titulo, String autor, double precio, boolean disponible) {
        this.idLibro = idLibro;
        this.titulo = titulo;
        this.autor = autor;
        this.precio = precio;
        this.disponible = disponible;
    }

    // Constructor sin número: para un libro nuevo.
    // El número será 0 hasta que MySQL le asigne uno, y empieza disponible
    public Libro(String titulo, String autor, double precio) {
        this(0, titulo, autor, precio, true);
    }

    // Getters y setters
    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    // En un boolean, el getter empieza por "is"
    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    // Ejemplo: [#1] Java desde Cero (Ana López) - 24,90 € | Disponible
    @Override
    public String toString() {
        String estado = disponible ? "Disponible" : "Prestado";
        // Locale español: los decimales salen con coma en cualquier ordenador
        return String.format(Locale.of("es", "ES"), "[#%d] %s (%s) - %.2f € | %s",
                idLibro, titulo, autor, precio, estado);
    }
}
