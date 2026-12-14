// El paquete (la carpeta) donde está esta clase
package com.cursojava.tienda.servicio;

// Las reglas de precios de la tienda. No guarda datos: solo calcula.
// Así, si cambia el IVA, se toca aquí y no en el molde Producto
public class ServicioPrecios {

    // El tipo de IVA: 21 %
    public static final double TIPO_IVA = 0.21;

    // Devuelve el precio con el IVA incluido
    public static double precioConIva(double precio) {
        return precio * (1 + TIPO_IVA);
    }
}
