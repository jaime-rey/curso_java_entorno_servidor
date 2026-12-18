package com.cursojava.tiendajdbc.app;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.DatosProducto;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.servicio.ProductoServicio;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Menú de consola para productos. El main cablea repo -> servicio -> app.
// La app recibe el servicio (no el repo) para las operaciones que pueden
// tener reglas, y el repo directo para las consultas puras (listar, contar).
@Slf4j
public class AppGestionTienda {

    private final ProductoRepository repo;
    private final ProductoServicio servicio;

    public AppGestionTienda(ProductoRepository repo, ProductoServicio servicio) {
        this.repo = repo;
        this.servicio = servicio;
    }

    public static void main() {
        ProductoRepository repo = new JdbcProductoRepository();
        ProductoServicio servicio = new ProductoServicio(repo);
        new AppGestionTienda(repo, servicio).ejecutar();
    }

    public void ejecutar() {
        log.info("=== GESTOR DE LA TIENDA (MySQL) ===");
        int opcion;
        do {
            mostrarMenu();
            opcion = Teclado.pedirEntero("Elige una opción: ", 0, 8);
            switch (opcion) {
                case 1 -> opcionListar();
                case 2 -> opcionBuscarPorId();
                case 3 -> opcionBuscarPorNombre();
                case 4 -> opcionAlta();
                case 5 -> opcionModificar();
                case 6 -> opcionEliminar();
                case 7 -> opcionEstadisticas();
                case 8 -> opcionReponerStock();
                case 0 -> log.info("[OK] ¡Hasta pronto!");
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----- MENÚ -----");
        System.out.println("1. Listar todos los productos");
        System.out.println("2. Buscar un producto por su id");
        System.out.println("3. Buscar productos por nombre");
        System.out.println("4. Dar de alta un producto");
        System.out.println("5. Modificar un producto");
        System.out.println("6. Eliminar un producto");
        System.out.println("7. Ver estadísticas del almacén");
        System.out.println("8. Reponer stock");
        System.out.println("0. Salir");
    }

    private void opcionListar() {
        List<Producto> catalogo = repo.listarTodos();
        if (catalogo.isEmpty()) {
            log.warn("[!] No hay productos todavía.");
            return;
        }
        log.info("=== CATÁLOGO ({} productos) ===", catalogo.size());
        catalogo.forEach(p -> log.info("{}", p));
    }

    private void opcionBuscarPorId() {
        int id = Teclado.pedirEntero("Id del producto: ", 1);
        Producto p = repo.buscarPorId(id);
        if (p == null) {
            log.warn("[!] No existe ningún producto con id {}.", id);
        } else {
            log.info("[OK] {}", p);
        }
    }

    private void opcionBuscarPorNombre() {
        String texto = Teclado.pedirTexto("Texto a buscar: ");
        List<Producto> encontrados = servicio.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            log.warn("[!] Ningún producto contiene \"{}\".", texto);
            return;
        }
        log.info("=== Encontrados {} ===", encontrados.size());
        encontrados.forEach(p -> log.info("{}", p));
    }

    private void opcionAlta() {
        log.info("--- ALTA DE PRODUCTO ---");
        DatosProducto datos = pedirDatos();
        Optional<Producto> guardado = servicio.alta(datos);
        guardado.ifPresentOrElse(
                p -> log.info("[OK] Guardado con id {}: {}", p.getIdProducto(), p),
                () -> log.warn("[X] No se ha podido guardar."));
    }

    private void opcionModificar() {
        log.info("--- MODIFICAR PRODUCTO ---");
        int id = Teclado.pedirEntero("Id del producto: ", 1);
        Producto actual = repo.buscarPorId(id);
        if (actual == null) {
            log.warn("[!] No existe ningún producto con id {}.", id);
            return;
        }
        log.info("Ahora: {}", actual);
        DatosProducto datos = pedirDatos();
        Optional<Producto> guardado = servicio.modificar(id, datos);
        guardado.ifPresentOrElse(
                p -> log.info("[OK] Actualizado: {}", p),
                () -> log.warn("[X] No se ha podido actualizar."));
    }

    private void opcionEliminar() {
        log.info("--- ELIMINAR PRODUCTO ---");
        int id = Teclado.pedirEntero("Id del producto: ", 1);
        Producto p = repo.buscarPorId(id);
        if (p == null) {
            log.warn("[!] No existe ningún producto con id {}.", id);
            return;
        }
        log.info("Vas a eliminar: {}", p);
        if (!Teclado.pedirSiNo("¿Seguro? (S/N): ")) {
            log.info("[!] Borrado cancelado.");
            return;
        }
        if (servicio.eliminar(id)) {
            log.info("[OK] Producto {} eliminado.", id);
        } else {
            log.warn("[X] No se ha podido eliminar.");
        }
    }

    private void opcionEstadisticas() {
        log.info("--- ESTADÍSTICAS DEL ALMACÉN ---");
        List<Producto> catalogo = repo.listarTodos();
        int totalProductos = repo.contarTotalProductos();
        int totalStock = catalogo.stream().mapToInt(Producto::getStock).sum();
        BigDecimal valorInventario = catalogo.stream()
                .map(p -> p.getPrecio().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        log.info("Productos distintos: {}", totalProductos);
        log.info("Unidades en stock: {}", totalStock);
        log.info("Valor del inventario: {} €", valorInventario);
    }

    private void opcionReponerStock() {
        log.info("--- REPONER STOCK ---");
        int id = Teclado.pedirEntero("Id del producto: ", 1);
        Producto actual = repo.buscarPorId(id);
        if (actual == null) {
            log.warn("[!] No existe ningún producto con id {}.", id);
            return;
        }
        log.info("Ahora: {}", actual);
        int unidades = Teclado.pedirEntero("Unidades que llegan: ", 1);
        Optional<Producto> repuesto = servicio.reponerStock(id, unidades);
        repuesto.ifPresentOrElse(
                p -> log.info("[OK] Nuevo stock: {}", p),
                () -> log.warn("[X] No se ha podido reponer."));
    }

    private DatosProducto pedirDatos() {
        String nombre = Teclado.pedirTexto("Nombre: ");
        BigDecimal precio = Teclado.pedirBigDecimalPositivo("Precio: ");
        int stock = Teclado.pedirEntero("Stock: ", 0);
        return new DatosProducto(nombre, precio, stock);
    }
}
