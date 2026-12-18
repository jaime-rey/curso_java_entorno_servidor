package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.dao.ClienteDAO;
import com.cursojava.tiendajdbc.modelo.Cliente;

import lombok.extern.slf4j.Slf4j;

// Prueba del ciclo CRUD completo del ClienteDAO: insertar -> listar -> buscar
// + actualizar -> eliminar. Cada paso hace log de lo que ha visto.
@Slf4j
public class PrincipalClienteDAO {

    public static void main() {
        ClienteDAO dao = new ClienteDAO();

        log.info("=== 1) INSERTAR ===");
        Cliente nuevo = new Cliente("Alberto Ñandú", "alberto@example.com", "600555666");
        dao.insertar(nuevo);
        log.info("Guardado con id {}: {}", nuevo.getIdCliente(), nuevo);

        log.info("=== 2) LISTAR TODOS ===");
        List<Cliente> todos = dao.listarTodos();
        todos.forEach(c -> log.info("{}", c));

        log.info("=== 3) BUSCAR + ACTUALIZAR ===");
        Cliente aEditar = dao.buscarPorId(nuevo.getIdCliente());
        aEditar.setTelefono(null);
        dao.actualizar(aEditar);
        log.info("Tras quitar el teléfono: {}", dao.buscarPorId(aEditar.getIdCliente()));

        log.info("=== 4) ELIMINAR ===");
        boolean borrado = dao.eliminar(nuevo.getIdCliente());
        log.info("¿Borrado? {} — total actual: {}", borrado, dao.listarTodos().size());
    }
}
