package com.cursojava.tiendajdbc.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.DatosProducto;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;

import lombok.extern.slf4j.Slf4j;

// Reglas de negocio sobre productos. La UI (Teclado) ya valida en origen,
// pero el servicio vuelve a validar (defensa en profundidad): si mañana
// los datos llegan de otro sitio (HTTP, fichero...) seguirán siendo válidos.
@Slf4j
public class ProductoServicio {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final ProductoRepository repo;

    public ProductoServicio(ProductoRepository repo) {
        this.repo = repo;
    }

    public Optional<Producto> alta(DatosProducto datos) {
        if (!datosValidos(datos)) {
            return Optional.empty();
        }
        Producto nuevo = new Producto(0, datos.nombre().trim(), datos.precio(), datos.stock());
        return repo.insertar(nuevo) ? Optional.of(nuevo) : Optional.empty();
    }

    public Optional<Producto> modificar(int id, DatosProducto datos) {
        if (!datosValidos(datos)) {
            return Optional.empty();
        }
        Producto p = repo.buscarPorId(id);
        if (p == null) {
            return Optional.empty();
        }
        p.setNombre(datos.nombre().trim());
        p.setPrecio(datos.precio());
        p.setStock(datos.stock());
        return repo.actualizar(p) ? Optional.of(p) : Optional.empty();
    }

    public boolean eliminar(int id) {
        return repo.eliminar(id);
    }

    // Suma las unidades que llegan al stock actual. Negativas no: para
    // descontar hay un flujo distinto (venta), que no es responsabilidad
    // de este método.
    public Optional<Producto> reponerStock(int id, int unidades) {
        if (unidades <= 0) {
            log.warn("[!] Unidades a reponer debe ser > 0: {}", unidades);
            return Optional.empty();
        }
        Producto p = repo.buscarPorId(id);
        if (p == null) {
            return Optional.empty();
        }
        int nuevoStock = p.getStock() + unidades;
        if (!repo.actualizarStock(id, nuevoStock)) {
            return Optional.empty();
        }
        p.setStock(nuevoStock);
        return Optional.of(p);
    }

    public Optional<Producto> subirPrecio(int id, BigDecimal porcentaje) {
        Producto p = repo.buscarPorId(id);
        if (p == null) {
            return Optional.empty();
        }
        BigDecimal multiplicador = BigDecimal.ONE
                .add(porcentaje.divide(CIEN, 10, RoundingMode.HALF_UP));
        BigDecimal nuevo = p.getPrecio()
                .multiply(multiplicador)
                .setScale(2, RoundingMode.HALF_UP);
        p.setPrecio(nuevo);
        return repo.actualizar(p) ? Optional.of(p) : Optional.empty();
    }

    // Una búsqueda vacía o en blanco devolvería "todo" si llegara al repo:
    // es más honesto no permitirla y que el caller lo note.
    public List<Producto> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return repo.buscarPorNombre(texto.trim());
    }

    private boolean datosValidos(DatosProducto datos) {
        if (datos == null) {
            log.warn("[!] Datos nulos");
            return false;
        }
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            log.warn("[!] Nombre vacío");
            return false;
        }
        if (datos.precio() == null || datos.precio().signum() <= 0) {
            log.warn("[!] Precio debe ser mayor que 0: {}", datos.precio());
            return false;
        }
        if (datos.stock() < 0) {
            log.warn("[!] Stock no puede ser negativo: {}", datos.stock());
            return false;
        }
        return true;
    }
}
