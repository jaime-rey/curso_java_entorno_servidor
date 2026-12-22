package com.cursojava.modelo;

// Clase modelo: cada objeto Socio es una fila de la tabla socio
public class Socio {

    // Atributos: uno por cada columna de la tabla
    private int idSocio;
    private String nombre;
    private String email;
    private String ciudad;

    // Constructor completo: para los socios leídos de MySQL
    public Socio(int idSocio, String nombre, String email, String ciudad) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.email = email;
        this.ciudad = ciudad;
    }

    // Constructor sin número: para un socio nuevo (0 hasta que MySQL le asigne uno)
    public Socio(String nombre, String email, String ciudad) {
        this(0, nombre, email, ciudad);
    }

    // Getters y setters
    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    // Ejemplo: [#1] Laura Gil | laura@correo.es | Sevilla
    @Override
    public String toString() {
        return String.format("[#%d] %s | %s | %s", idSocio, nombre, email, ciudad);
    }
}
