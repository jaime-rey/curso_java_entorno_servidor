package com.cursojava.exception;

public class EntidadNoEncontradaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntidadNoEncontradaException(String entidad, int id) {
        super("No existe " + entidad + " con ID " + id + ".");
    }
}
