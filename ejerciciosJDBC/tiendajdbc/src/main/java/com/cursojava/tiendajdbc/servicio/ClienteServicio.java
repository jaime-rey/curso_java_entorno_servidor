package com.cursojava.tiendajdbc.servicio;

import java.util.Optional;
import java.util.regex.Pattern;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;

import lombok.extern.slf4j.Slf4j;

// Reglas de negocio sobre clientes. El teléfono puede faltar; el email
// no puede y tiene formato mínimo. El UNIQUE de BD es la verdad final,
// pero validar antes evita un ida-y-vuelta a MySQL para errores obvios.
@Slf4j
public class ClienteServicio {

    // Regex minimalista: algo@algo.algo. Suficiente para pillar erratas
    // típicas (email sin @, sin dominio) sin pretender cumplir la RFC 5322.
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ClienteRepository repo;

    public ClienteServicio(ClienteRepository repo) {
        this.repo = repo;
    }

    public Optional<Cliente> alta(DatosCliente datos) {
        if (!datosValidos(datos)) {
            return Optional.empty();
        }
        Cliente nuevo = new Cliente(0,
                datos.nombre().trim(),
                datos.email().trim(),
                normalizar(datos.telefono()));
        return repo.insertar(nuevo) ? Optional.of(nuevo) : Optional.empty();
    }

    public Optional<Cliente> modificar(int id, DatosCliente datos) {
        if (!datosValidos(datos)) {
            return Optional.empty();
        }
        Cliente c = repo.buscarPorId(id);
        if (c == null) {
            return Optional.empty();
        }
        c.setNombre(datos.nombre().trim());
        c.setEmail(datos.email().trim());
        c.setTelefono(normalizar(datos.telefono()));
        return repo.actualizar(c) ? Optional.of(c) : Optional.empty();
    }

    public boolean eliminar(int id) {
        return repo.eliminar(id);
    }

    private boolean datosValidos(DatosCliente datos) {
        if (datos == null) {
            log.warn("[!] Datos nulos");
            return false;
        }
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            log.warn("[!] Nombre vacío");
            return false;
        }
        if (datos.email() == null || !EMAIL.matcher(datos.email().trim()).matches()) {
            log.warn("[!] Email con formato incorrecto: {}", datos.email());
            return false;
        }
        return true;
    }

    // Vacío o espacios -> null, para que la BD guarde NULL y no una cadena vacía.
    private String normalizar(String telefono) {
        return (telefono == null || telefono.isBlank()) ? null : telefono.trim();
    }
}
