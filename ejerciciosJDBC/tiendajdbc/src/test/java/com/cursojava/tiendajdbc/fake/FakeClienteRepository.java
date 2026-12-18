package com.cursojava.tiendajdbc.fake;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;

// Implementación en memoria del repositorio de clientes. Simula el
// UNIQUE del email: insertar con un email ya existente devuelve false.
public class FakeClienteRepository implements ClienteRepository {

    private final Map<Integer, Cliente> datos = new HashMap<>();
    private final AtomicInteger siguienteId = new AtomicInteger(1);

    @Override
    public boolean insertar(Cliente c) {
        if (emailDuplicado(c.getEmail(), 0)) {
            return false;
        }
        c.setIdCliente(siguienteId.getAndIncrement());
        datos.put(c.getIdCliente(), c);
        return true;
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public Cliente buscarPorId(int id) {
        return datos.get(id);
    }

    @Override
    public boolean actualizar(Cliente c) {
        if (!datos.containsKey(c.getIdCliente())) {
            return false;
        }
        if (emailDuplicado(c.getEmail(), c.getIdCliente())) {
            return false;
        }
        datos.put(c.getIdCliente(), c);
        return true;
    }

    @Override
    public boolean eliminar(int id) {
        return datos.remove(id) != null;
    }

    private boolean emailDuplicado(String email, int idExcluir) {
        for (Cliente otro : datos.values()) {
            if (otro.getIdCliente() != idExcluir && otro.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}
