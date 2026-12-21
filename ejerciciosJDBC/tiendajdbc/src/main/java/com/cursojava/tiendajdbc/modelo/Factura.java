package com.cursojava.tiendajdbc.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.Getter;
import lombok.Setter;

// Una FACTURA: la cabecera (número, cliente, fecha, total) y su lista de líneas.
// Puede tener varios tipos de IVA conviviendo (al 21%, al 10%, al 4% o exento),
// como un ticket de súper: el total se desglosa en "tramos" por tipo.
@Getter
@Setter
public class Factura {

    private int idFactura;
    private int idCliente;
    private String nombreCliente;
    private String dniCliente;
    private LocalDate fecha;
    private BigDecimal total;
    private final List<LineaFactura> lineas = new ArrayList<>();

    // CONSTRUCTOR 1: factura NUEVA, aún sin número, sin fecha y sin total.
    public Factura(int idCliente, String nombreCliente, String dniCliente) {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.dniCliente = dniCliente;
    }

    // CONSTRUCTOR 2: factura LEÍDA de MySQL, con la cabecera entera.
    public Factura(int idFactura, int idCliente, String nombreCliente, String dniCliente,
                   LocalDate fecha, BigDecimal total) {
        this.idFactura = idFactura;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.dniCliente = dniCliente;
        this.fecha = fecha;
        this.total = total;
    }

    public void agregarLinea(LineaFactura linea) {
        lineas.add(linea);
    }

    // Base imponible total, sumando los subtotales de todas las líneas.
    public BigDecimal calcularBase() {
        return lineas.stream()
                .map(LineaFactura::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // IVA total, sumando el IVA de cada línea.
    public BigDecimal calcularIva() {
        return lineas.stream()
                .map(LineaFactura::getIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Total con IVA incluido.
    public BigDecimal calcularTotal() {
        return calcularBase().add(calcularIva());
    }

    // Desglose por tipo de IVA: para cada tipo, la base y el IVA acumulados.
    // TreeMap para que siempre salgan ordenados (0%, 4%, 10%, 21%).
    public Map<BigDecimal, Tramo> calcularTramos() {
        Map<BigDecimal, Tramo> tramos = new TreeMap<>();
        for (LineaFactura l : lineas) {
            tramos.computeIfAbsent(l.getTipoIva(), t -> new Tramo())
                    .acumular(l.getSubtotal(), l.getIva());
        }
        return tramos;
    }

    // Base e IVA acumulados para un tipo concreto. Mutable solo para calcularTramos().
    @Getter
    public static class Tramo {
        private BigDecimal base = BigDecimal.ZERO;
        private BigDecimal iva = BigDecimal.ZERO;

        void acumular(BigDecimal baseLinea, BigDecimal ivaLinea) {
            this.base = this.base.add(baseLinea);
            this.iva = this.iva.add(ivaLinea);
        }
    }
}
