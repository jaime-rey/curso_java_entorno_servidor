package com.cursojava.tiendajdbc.repositorio;

import com.cursojava.tiendajdbc.modelo.Factura;
import java.math.BigDecimal;
import java.util.List;

// Contrato del repositorio de facturas. Sin SQL ni dependencias de JDBC:
// la app depende de esta interfaz, no de la implementación.
public interface FacturaRepository {

    // Guarda cabecera, líneas y descuenta stock en UNA sola transacción.
    // Si cualquier línea no tiene stock suficiente, hace rollback de TODO
    // (ninguna línea se guarda, ningún stock baja).
    // Devuelve true si la factura quedó guardada; false si se canceló.
    // En caso de true, deja el idFactura rellenado en el objeto.
    boolean crearFactura(Factura factura);

    // Factura COMPLETA (cabecera + líneas), o null si no existe.
    Factura buscarPorId(int idFactura);

    // Todas las facturas con solo la cabecera (sin líneas). Para el listado.
    List<Factura> listarTodas();

    // Las facturas de un cliente concreto, solo cabecera.
    List<Factura> listarPorCliente(int idCliente);

    // Suma de todos los totales. Devuelve 0 si no hay facturas (COALESCE).
    BigDecimal totalFacturado();
}
