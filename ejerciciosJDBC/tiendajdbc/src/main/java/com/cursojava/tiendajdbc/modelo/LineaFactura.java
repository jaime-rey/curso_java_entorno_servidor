package com.cursojava.tiendajdbc.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// Una línea de la factura: un producto, cuántas unidades, a qué precio y con qué IVA
// se vendió. precio_unitario y tipo_iva se COPIAN del producto el día de la venta:
// si mañana cambian, la factura antigua tiene que seguir diciendo lo mismo.
@Getter
@Setter
@AllArgsConstructor
public class LineaFactura {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private int idLinea;
    private int idProducto;
    private String nombreProducto;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal tipoIva;

    // CONSTRUCTOR 2, sin idLinea: para una línea NUEVA que todavía no está en MySQL.
    public LineaFactura(int idProducto, String nombreProducto, int cantidad,
                        BigDecimal precioUnitario, BigDecimal tipoIva) {
        this(0, idProducto, nombreProducto, cantidad, precioUnitario, tipoIva);
    }

    // Base de la línea: precio * cantidad, sin IVA.
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    // El IVA de esta línea: subtotal * tipo / 100, redondeado a 2 decimales.
    public BigDecimal getIva() {
        return getSubtotal()
                .multiply(tipoIva)
                .divide(CIEN, 2, RoundingMode.HALF_UP);
    }

    // Lo que cuesta la línea con IVA incluido.
    public BigDecimal getTotalLinea() {
        return getSubtotal().add(getIva());
    }

    @Override
    public String toString() {
        return "%d x %s (%s €, IVA %s%%) = %s €".formatted(
                cantidad, nombreProducto, precioUnitario, tipoIva.stripTrailingZeros().toPlainString(), getTotalLinea());
    }
}
