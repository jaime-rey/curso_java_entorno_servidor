package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcClienteRepository;
import com.cursojava.tiendajdbc.modelo.Cliente;

import lombok.extern.slf4j.Slf4j;

// Prueba del ciclo CRUD completo del ClienteDAO: insertar -> listar -> buscar
// + actualizar -> eliminar. Cada paso hace log de lo que ha visto.
@Slf4j
public class PrincipalClienteDAO {

    public static void main() {
        ClienteRepository repo = new JdbcClienteRepository();

        log.info("=== 1) INSERTAR ===");
        Cliente nuevo = new Cliente("Alberto Ñandú", "12345678Z", "alberto@example.com", "600555666");
        repo.insertar(nuevo);
        log.info("Guardado con id {}: {}", nuevo.getIdCliente(), nuevo);

        log.info("=== 2) LISTAR TODOS ===");
        List<Cliente> todos = repo.listarTodos();
        todos.forEach(c -> log.info("{}", c));

        log.info("=== 3) BUSCAR + ACTUALIZAR ===");
        Cliente aEditar = repo.buscarPorId(nuevo.getIdCliente());
        aEditar.setTelefono(null);
        repo.actualizar(aEditar);
        log.info("Tras quitar el teléfono: {}", repo.buscarPorId(aEditar.getIdCliente()));

        log.info("=== 4) ELIMINAR ===");
        boolean borrado = repo.eliminar(nuevo.getIdCliente());
        log.info("¿Borrado? {} — total actual: {}", borrado, repo.listarTodos().size());
    }
}
