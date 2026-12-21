package com.cursojava.tiendajdbc.repositorio;

import java.util.List;

import com.cursojava.tiendajdbc.modelo.Cliente;

// Contrato de acceso a datos para la tabla cliente. Igual que ProductoRepository,
// la impl por defecto es JdbcClienteRepository.
public interface ClienteRepository {

    boolean insertar(Cliente c);

    List<Cliente> listarTodos();

    Cliente buscarPorId(int id);

    // Único por el UNIQUE de la columna dni: null si no hay cliente con ese DNI.
    Cliente buscarPorDni(String dni);

    // Fragmento de nombre, case-insensitive. Lista vacía si no hay coincidencias.
    List<Cliente> buscarPorNombre(String texto);

    boolean actualizar(Cliente c);

    boolean eliminar(int id);
}
