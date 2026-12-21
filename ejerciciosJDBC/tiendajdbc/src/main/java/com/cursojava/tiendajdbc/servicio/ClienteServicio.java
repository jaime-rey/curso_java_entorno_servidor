package com.cursojava.tiendajdbc.servicio;

import java.util.List;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.DniNie;
import com.cursojava.tiendajdbc.modelo.Email;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.util.Result;

import lombok.extern.slf4j.Slf4j;

// Reglas de negocio sobre clientes. Las operaciones que pueden fallar
// devuelven Result: el llamador sabe EXACTAMENTE por qué, en vez de recibir
// un Optional.empty genérico. El UNIQUE de BD sigue siendo la verdad final,
// pero validar antes evita un ida-y-vuelta a MySQL para errores obvios.
@Slf4j
public class ClienteServicio {

    private final ClienteRepository repo;

    public ClienteServicio(ClienteRepository repo) {
        this.repo = repo;
    }

    public Result<Cliente, ErrorCliente> alta(DatosCliente datos) {
        ErrorCliente invalido = validar(datos);
        if (invalido != null) return Result.err(invalido);

        Cliente nuevo = new Cliente(0,
                datos.nombre().trim(),
                DniNie.normalizar(datos.dni()),
                datos.email().trim(),
                normalizar(datos.telefono()));
        return repo.insertar(nuevo)
                ? Result.ok(nuevo)
                : Result.err(ErrorCliente.EMAIL_O_DNI_DUPLICADO);
    }

    public Result<Cliente, ErrorCliente> modificar(int id, DatosCliente datos) {
        ErrorCliente invalido = validar(datos);
        if (invalido != null) return Result.err(invalido);

        Cliente c = repo.buscarPorId(id);
        if (c == null) return Result.err(ErrorCliente.NO_ENCONTRADO);

        c.setNombre(datos.nombre().trim());
        c.setDni(DniNie.normalizar(datos.dni()));
        c.setEmail(datos.email().trim());
        c.setTelefono(normalizar(datos.telefono()));
        return repo.actualizar(c)
                ? Result.ok(c)
                : Result.err(ErrorCliente.EMAIL_O_DNI_DUPLICADO);
    }

    // Boolean sigue bastando aquí: delete solo puede fallar porque no exista,
    // y el id ya es dato del caller.
    public boolean eliminar(int id) {
        return repo.eliminar(id);
    }

    // Normaliza el DNI (trim + upper) antes de preguntar al repo: así "12345678z"
    // encuentra al cliente aunque se guardara en mayúsculas.
    public Optional<Cliente> buscarPorDni(String dni) {
        return Optional.ofNullable(repo.buscarPorDni(DniNie.normalizar(dni)));
    }

    // Texto en blanco devolvería "todo" si llegara al repo (patrón LIKE "%%"):
    // es más honesto no permitirlo.
    public List<Cliente> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        return repo.buscarPorNombre(texto.trim());
    }

    // Devuelve el PRIMER motivo por el que los datos no son válidos, o null
    // si lo son. Orden: estructural -> formato -> reglas de dominio.
    private ErrorCliente validar(DatosCliente datos) {
        if (datos == null) return ErrorCliente.DATOS_NULOS;
        if (datos.nombre() == null || datos.nombre().isBlank()) return ErrorCliente.NOMBRE_VACIO;
        if (!Email.esValido(datos.email())) return ErrorCliente.EMAIL_INVALIDO;
        if (!DniNie.esValido(datos.dni())) return ErrorCliente.DNI_INVALIDO;
        return null;
    }

    // Vacío o espacios -> null, para que la BD guarde NULL y no una cadena vacía.
    private String normalizar(String telefono) {
        return (telefono == null || telefono.isBlank()) ? null : telefono.trim();
    }
}
