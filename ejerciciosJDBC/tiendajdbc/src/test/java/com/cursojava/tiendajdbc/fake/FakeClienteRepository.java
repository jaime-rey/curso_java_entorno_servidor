package com.cursojava.tiendajdbc.fake;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;

// Implementación en memoria del repositorio de clientes. Simula el UNIQUE
// de email y de DNI: insertar con cualquiera de los dos duplicado devuelve false.
public class FakeClienteRepository implements ClienteRepository {

    private final Map<Integer, Cliente> datos = new HashMap<>();
    private final AtomicInteger siguienteId = new AtomicInteger(1);

    @Override
    public boolean insertar(Cliente c) {
        if (emailDuplicado(c.getEmail(), 0) || dniDuplicado(c.getDni(), 0)) {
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
    public Cliente buscarPorDni(String dni) {
        if (dni == null) return null;
        return datos.values().stream()
                .filter(c -> dni.equalsIgnoreCase(c.getDni()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Cliente> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) return new ArrayList<>();
        String aguja = texto.toLowerCase();
        return datos.values().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(aguja))
                .toList();
    }

    @Override
    public boolean actualizar(Cliente c) {
        if (!datos.containsKey(c.getIdCliente())) {
            return false;
        }
        if (emailDuplicado(c.getEmail(), c.getIdCliente())
                || dniDuplicado(c.getDni(), c.getIdCliente())) {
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

    private boolean dniDuplicado(String dni, int idExcluir) {
        if (dni == null) return false;
        for (Cliente otro : datos.values()) {
            if (otro.getIdCliente() != idExcluir && dni.equalsIgnoreCase(otro.getDni())) {
                return true;
            }
        }
        return false;
    }
}
