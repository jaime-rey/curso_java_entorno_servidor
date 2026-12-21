package com.cursojava.tiendajdbc.modelo;

import java.util.regex.Pattern;

// Validador minimalista de email: algo@algo.algo. Suficiente para pillar
// erratas típicas sin pretender cumplir la RFC 5322.
public final class Email {

    private Email() {}

    private static final Pattern PATRON = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static boolean esValido(String email) {
        return email != null && PATRON.matcher(email.trim()).matches();
    }
}
