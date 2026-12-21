package com.cursojava.tiendajdbc.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.cursojava.tiendajdbc.dto.DatosProducto;
import com.cursojava.tiendajdbc.modelo.Iva;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.util.Result;

import lombok.extern.slf4j.Slf4j;

// Reglas de negocio sobre productos. Las operaciones que pueden fallar
// devuelven Result con el motivo exacto. La UI valida en origen, pero el
// servicio vuelve a validar: si mañana los datos llegan de otro sitio
// (HTTP, fichero...) seguirán siendo correctos.
@Slf4j
public class ProductoServicio {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final ProductoRepository repo;

    public ProductoServicio(ProductoRepository repo) {
        this.repo = repo;
    }

    public Result<Producto, ErrorProducto> alta(DatosProducto datos) {
        ErrorProducto invalido = validar(datos);
        if (invalido != null) return Result.err(invalido);

        Producto nuevo = new Producto(0, datos.nombre().trim(),
                datos.precio(), datos.stock(), datos.tipoIva());
        return repo.insertar(nuevo)
                ? Result.ok(nuevo)
                : Result.err(ErrorProducto.NO_SE_PUDO_GUARDAR);
    }

    public Result<Producto, ErrorProducto> modificar(int id, DatosProducto datos) {
        ErrorProducto invalido = validar(datos);
        if (invalido != null) return Result.err(invalido);

        Producto p = repo.buscarPorId(id);
        if (p == null) return Result.err(ErrorProducto.NO_ENCONTRADO);

        p.setNombre(datos.nombre().trim());
        p.setPrecio(datos.precio());
        p.setStock(datos.stock());
        p.setTipoIva(datos.tipoIva());
        return repo.actualizar(p)
                ? Result.ok(p)
                : Result.err(ErrorProducto.NO_SE_PUDO_GUARDAR);
    }

    public boolean eliminar(int id) {
        return repo.eliminar(id);
    }

    // Suma las unidades que llegan al stock actual. Negativas no: para
    // descontar hay un flujo distinto (venta), que no es responsabilidad
    // de este método.
    public Result<Producto, ErrorProducto> reponerStock(int id, int unidades) {
        if (unidades <= 0) return Result.err(ErrorProducto.UNIDADES_INVALIDAS);
        Producto p = repo.buscarPorId(id);
        if (p == null) return Result.err(ErrorProducto.NO_ENCONTRADO);

        int nuevoStock = p.getStock() + unidades;
        if (!repo.actualizarStock(id, nuevoStock)) {
            return Result.err(ErrorProducto.NO_SE_PUDO_GUARDAR);
        }
        p.setStock(nuevoStock);
        return Result.ok(p);
    }

    public Result<Producto, ErrorProducto> subirPrecio(int id, BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() <= 0) {
            return Result.err(ErrorProducto.PORCENTAJE_INVALIDO);
        }
        Producto p = repo.buscarPorId(id);
        if (p == null) return Result.err(ErrorProducto.NO_ENCONTRADO);

        BigDecimal multiplicador = BigDecimal.ONE
                .add(porcentaje.divide(CIEN, 10, RoundingMode.HALF_UP));
        BigDecimal nuevo = p.getPrecio()
                .multiply(multiplicador)
                .setScale(2, RoundingMode.HALF_UP);
        p.setPrecio(nuevo);
        return repo.actualizar(p)
                ? Result.ok(p)
                : Result.err(ErrorProducto.NO_SE_PUDO_GUARDAR);
    }

    // Una búsqueda vacía o en blanco devolvería "todo" si llegara al repo:
    // es más honesto no permitirla y que el caller lo note.
    public List<Producto> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return repo.buscarPorNombre(texto.trim());
    }

    private ErrorProducto validar(DatosProducto datos) {
        if (datos == null) return ErrorProducto.DATOS_NULOS;
        if (datos.nombre() == null || datos.nombre().isBlank()) return ErrorProducto.NOMBRE_VACIO;
        if (datos.precio() == null || datos.precio().signum() <= 0) return ErrorProducto.PRECIO_INVALIDO;
        if (datos.stock() < 0) return ErrorProducto.STOCK_NEGATIVO;
        if (!Iva.esValido(datos.tipoIva())) return ErrorProducto.TIPO_IVA_INVALIDO;
        return null;
    }
}
