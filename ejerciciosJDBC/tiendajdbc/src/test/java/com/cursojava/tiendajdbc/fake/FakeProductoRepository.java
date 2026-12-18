package com.cursojava.tiendajdbc.fake;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;

// Implementación en memoria del repositorio de productos. Sirve para
// tests unitarios del servicio: sin BD, sin JDBC, sin SQL. El id
// autoincremental lo simula AtomicInteger.
public class FakeProductoRepository implements ProductoRepository {

    private final Map<Integer, Producto> datos = new HashMap<>();
    private final AtomicInteger siguienteId = new AtomicInteger(1);

    @Override
    public boolean insertar(Producto p) {
        p.setIdProducto(siguienteId.getAndIncrement());
        datos.put(p.getIdProducto(), p);
        return true;
    }

    @Override
    public List<Producto> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public Producto buscarPorId(int id) {
        return datos.get(id);
    }

    @Override
    public Map<Integer, Producto> buscarPorIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, Producto> encontrados = new HashMap<>();
        for (Integer id : ids) {
            Producto p = datos.get(id);
            if (p != null) {
                encontrados.put(id, p);
            }
        }
        return encontrados;
    }

    @Override
    public boolean actualizar(Producto p) {
        if (!datos.containsKey(p.getIdProducto())) {
            return false;
        }
        datos.put(p.getIdProducto(), p);
        return true;
    }

    @Override
    public boolean eliminar(int id) {
        return datos.remove(id) != null;
    }

    @Override
    public List<Producto> buscarPorNombre(String nombre) {
        String filtro = nombre.toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : datos.values()) {
            if (p.getNombre().toLowerCase().contains(filtro)) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public List<Producto> listarConStockBajo(int umbral) {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : datos.values()) {
            if (p.getStock() < umbral) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    @Override
    public boolean actualizarStock(int id, int nuevoStock) {
        Producto p = datos.get(id);
        if (p == null) {
            return false;
        }
        p.setStock(nuevoStock);
        return true;
    }

    @Override
    public int contarTotalProductos() {
        return datos.size();
    }
}
