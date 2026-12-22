package com.cursojava.modelo;

// Clase modelo: un préstamo leído de MySQL, con el título del libro y el nombre del socio.
// No tiene setters: solo se usa para mostrar los datos
public class Prestamo {

    // Atributos
    private int idPrestamo;
    private int idLibro;
    private String tituloLibro;
    private int idSocio;
    private String nombreSocio;
    private String fechaPrestamo;
    private String fechaDevolucion; // null si no se ha devuelto

    // Constructor completo
    public Prestamo(int idPrestamo, int idLibro, String tituloLibro, int idSocio, String nombreSocio,
            String fechaPrestamo, String fechaDevolucion) {
        this.idPrestamo = idPrestamo;
        this.idLibro = idLibro;
        this.tituloLibro = tituloLibro;
        this.idSocio = idSocio;
        this.nombreSocio = nombreSocio;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
    }

    // Getters
    public int getIdPrestamo() {
        return idPrestamo;
    }

    public int getIdLibro() {
        return idLibro;
    }

    public String getTituloLibro() {
        return tituloLibro;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public String getNombreSocio() {
        return nombreSocio;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    // Ejemplo: Préstamo #1 | Servidores con Node.js -> Laura Gil | desde 2026-12-01 | Sin devolver
    @Override
    public String toString() {
        String estado = fechaDevolucion == null ? "Sin devolver" : "Devuelto el " + fechaDevolucion;
        return String.format("Préstamo #%d | %s -> %s | desde %s | %s",
                idPrestamo, tituloLibro, nombreSocio, fechaPrestamo, estado);
    }
}
