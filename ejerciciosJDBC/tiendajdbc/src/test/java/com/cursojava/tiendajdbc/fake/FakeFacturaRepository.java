package com.cursojava.tiendajdbc.fake;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.LineaFactura;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.FacturaRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;

// Repositorio de facturas en memoria. Simula la transacción: descuenta stock
// SOLO si TODAS las líneas tienen suficiente; si alguna falla, no se guarda
// ninguna y los stocks quedan intactos. Para probar el "sin stock" del
// repositorio real sin tocar MySQL.
public class FakeFacturaRepository implements FacturaRepository {

    private final Map<Integer, Factura> datos = new HashMap<>();
    private final AtomicInteger siguienteId = new AtomicInteger(1);
    private final ProductoRepository productoRepo;

    public FakeFacturaRepository(ProductoRepository productoRepo) {
        this.productoRepo = productoRepo;
    }

    @Override
    public boolean crearFactura(Factura factura) {
        // Comprueba stock de todas las líneas ANTES de tocar nada.
        for (LineaFactura l : factura.getLineas()) {
            Producto p = productoRepo.buscarPorId(l.getIdProducto());
            if (p == null || p.getStock() < l.getCantidad()) {
                return false;
            }
        }
        // Descuenta stock y guarda la factura.
        for (LineaFactura l : factura.getLineas()) {
            Producto p = productoRepo.buscarPorId(l.getIdProducto());
            productoRepo.actualizarStock(p.getIdProducto(), p.getStock() - l.getCantidad());
        }
        factura.setIdFactura(siguienteId.getAndIncrement());
        factura.setFecha(LocalDate.now());
        factura.setTotal(factura.calcularTotal());
        datos.put(factura.getIdFactura(), factura);
        return true;
    }

    @Override
    public Factura buscarPorId(int idFactura) {
        return datos.get(idFactura);
    }

    @Override
    public List<Factura> listarTodas() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public List<Factura> listarPorCliente(int idCliente) {
        return datos.values().stream()
                .filter(f -> f.getIdCliente() == idCliente)
                .toList();
    }

    @Override
    public BigDecimal totalFacturado() {
        return datos.values().stream()
                .map(Factura::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
