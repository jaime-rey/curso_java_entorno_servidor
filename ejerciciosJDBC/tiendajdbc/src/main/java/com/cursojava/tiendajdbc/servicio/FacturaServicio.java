package com.cursojava.tiendajdbc.servicio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.NuevaFactura;
import com.cursojava.tiendajdbc.dto.NuevaFactura.NuevaLinea;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.LineaFactura;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.repositorio.FacturaRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.util.Result;

import lombok.extern.slf4j.Slf4j;

// Reglas de negocio sobre facturas. Compone la Factura leyendo el precio y el
// tipo de IVA actuales de cada producto (se congelan en la línea). Devuelve
// Result con el motivo exacto cuando algo impide guardarla.
@Slf4j
public class FacturaServicio {

    private final FacturaRepository facturaRepo;
    private final ProductoRepository productoRepo;
    private final ClienteRepository clienteRepo;

    public FacturaServicio(FacturaRepository facturaRepo,
                           ProductoRepository productoRepo,
                           ClienteRepository clienteRepo) {
        this.facturaRepo = facturaRepo;
        this.productoRepo = productoRepo;
        this.clienteRepo = clienteRepo;
    }

    public Result<Factura, ErrorFactura> crearFactura(NuevaFactura datos) {
        if (datos == null) return Result.err(ErrorFactura.DATOS_NULOS);
        if (datos.lineas() == null || datos.lineas().isEmpty()) {
            return Result.err(ErrorFactura.SIN_LINEAS);
        }
        Cliente cliente = clienteRepo.buscarPorId(datos.idCliente());
        if (cliente == null) return Result.err(ErrorFactura.CLIENTE_NO_ENCONTRADO);

        Factura factura = new Factura(cliente.getIdCliente(), cliente.getNombre(), cliente.getDni());
        for (NuevaLinea nl : datos.lineas()) {
            if (nl.cantidad() <= 0) return Result.err(ErrorFactura.CANTIDAD_INVALIDA);
            Producto p = productoRepo.buscarPorId(nl.idProducto());
            if (p == null) return Result.err(ErrorFactura.PRODUCTO_NO_ENCONTRADO);
            factura.agregarLinea(new LineaFactura(
                    p.getIdProducto(), p.getNombre(), nl.cantidad(),
                    p.getPrecio(), p.getTipoIva()));
        }
        // La comprobación atómica de stock la hace el repo en la transacción.
        return facturaRepo.crearFactura(factura)
                ? Result.ok(factura)
                : Result.err(ErrorFactura.SIN_STOCK);
    }

    public Result<Factura, ErrorFactura> verFactura(int idFactura) {
        Factura f = facturaRepo.buscarPorId(idFactura);
        return f == null ? Result.err(ErrorFactura.NO_ENCONTRADA) : Result.ok(f);
    }

    public List<Factura> listarTodas() {
        return facturaRepo.listarTodas();
    }

    // Empty cuando el cliente no existe; lista (puede estar vacía) cuando existe.
    public Optional<List<Factura>> listarPorCliente(int idCliente) {
        if (clienteRepo.buscarPorId(idCliente) == null) {
            return Optional.empty();
        }
        return Optional.of(facturaRepo.listarPorCliente(idCliente));
    }

    public BigDecimal totalFacturado() {
        return facturaRepo.totalFacturado();
    }
}
