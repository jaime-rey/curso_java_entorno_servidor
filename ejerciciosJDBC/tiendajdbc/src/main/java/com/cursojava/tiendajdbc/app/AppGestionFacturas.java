package com.cursojava.tiendajdbc.app;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.NuevaFactura;
import com.cursojava.tiendajdbc.dto.NuevaFactura.NuevaLinea;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.DniNie;
import com.cursojava.tiendajdbc.modelo.Empresa;
import com.cursojava.tiendajdbc.modelo.Factura;
import com.cursojava.tiendajdbc.modelo.LineaFactura;
import com.cursojava.tiendajdbc.modelo.Producto;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.repositorio.FacturaRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcClienteRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcFacturaRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcProductoRepository;
import com.cursojava.tiendajdbc.repositorio.ProductoRepository;
import com.cursojava.tiendajdbc.servicio.ErrorFactura;
import com.cursojava.tiendajdbc.servicio.FacturaServicio;
import com.cursojava.tiendajdbc.util.Result;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Menú de consola para facturas. Reúne cliente, productos y servicio para
// permitir crear, ver y consultar facturas.
@Slf4j
public class AppGestionFacturas {

    private final FacturaRepository facturaRepo;
    private final ProductoRepository productoRepo;
    private final ClienteRepository clienteRepo;
    private final FacturaServicio servicio;

    public AppGestionFacturas(FacturaRepository facturaRepo,
            ProductoRepository productoRepo,
            ClienteRepository clienteRepo,
            FacturaServicio servicio) {
        this.facturaRepo = facturaRepo;
        this.productoRepo = productoRepo;
        this.clienteRepo = clienteRepo;
        this.servicio = servicio;
    }

    public static void main() {
        FacturaRepository facturaRepo = new JdbcFacturaRepository();
        ProductoRepository productoRepo = new JdbcProductoRepository();
        ClienteRepository clienteRepo = new JdbcClienteRepository();
        FacturaServicio servicio = new FacturaServicio(facturaRepo, productoRepo, clienteRepo);
        new AppGestionFacturas(facturaRepo, productoRepo, clienteRepo, servicio).ejecutar();
    }

    public void ejecutar() {
        log.info("=== GESTOR DE FACTURAS (MySQL) ===");
        int opcion;
        do {
            mostrarMenu();
            opcion = Teclado.pedirEntero("Elige una opción: ", 0, 5);
            switch (opcion) {
                case 1 -> opcionNuevaFactura();
                case 2 -> opcionVerFactura();
                case 3 -> opcionListarTodas();
                case 4 -> opcionListarPorCliente();
                case 5 -> opcionTotalFacturado();
                case 0 -> log.info("[OK] ¡Hasta pronto!");
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----- MENÚ -----");
        System.out.println("1. Nueva factura");
        System.out.println("2. Ver una factura");
        System.out.println("3. Listar todas las facturas");
        System.out.println("4. Facturas de un cliente");
        System.out.println("5. Total facturado");
        System.out.println("0. Salir");
    }

    private void opcionNuevaFactura() {
        log.info("--- NUEVA FACTURA ---");
        Cliente cliente = pedirCliente();
        if (cliente == null) return;
        log.info("Cliente: {} ({})", cliente.getNombre(), cliente.getDni());

        List<NuevaLinea> lineas = pedirLineas();
        if (lineas.isEmpty()) {
            log.warn("[!] La factura no tiene líneas: no se guarda.");
            return;
        }

        // Pre-calculamos un total provisional para que el usuario lo vea antes
        // de confirmar. El total definitivo lo calcula el servicio al guardar.
        BigDecimal totalProvisional = calcularTotalProvisional(lineas);
        log.info("Total con IVA (provisional): {} €", totalProvisional);

        if (!Teclado.pedirSiNo("¿Guardar la factura? (S/N): ")) {
            log.info("[!] Factura cancelada.");
            return;
        }

        Result<Factura, ErrorFactura> resultado =
                servicio.crearFactura(new NuevaFactura(cliente.getIdCliente(), lineas));
        resultado.match(
                f -> {
                    log.info("[OK] Factura #{} guardada.", f.getIdFactura());
                    // Releída de MySQL para verla como quedó.
                    servicio.verFactura(f.getIdFactura()).ifOk(this::imprimirFactura);
                },
                error -> log.warn("[X] {}", error.mensaje()));
    }

    // Submenú de búsqueda de cliente: por DNI, por nombre o por id. Centralizado
    // para que cualquier opción que necesite un cliente (nueva factura, listar
    // por cliente...) tenga las tres formas de encontrarlo sin duplicar código.
    private Cliente pedirCliente() {
        System.out.println("¿Cómo buscar al cliente?");
        System.out.println("  1. Por DNI");
        System.out.println("  2. Por nombre");
        System.out.println("  3. Por id");
        int modo = Teclado.pedirEntero("Elige una opción: ", 1, 3);
        return switch (modo) {
            case 1 -> buscarClientePorDni();
            case 2 -> buscarClientePorNombre();
            default -> buscarClientePorId();
        };
    }

    private Cliente buscarClientePorDni() {
        String dni = Teclado.pedirTextoValidado(
                "DNI o NIE del cliente: ",
                "DNI/NIE inválido. Formato: 8 dígitos + letra, o X/Y/Z + 7 dígitos + letra.",
                DniNie::esValido);
        Cliente cliente = clienteRepo.buscarPorDni(DniNie.normalizar(dni));
        if (cliente == null) {
            log.warn("[!] No hay ningún cliente con DNI {}.", DniNie.normalizar(dni));
        }
        return cliente;
    }

    // Lista las coincidencias y, si hay varias, pide al usuario que elija.
    private Cliente buscarClientePorNombre() {
        String texto = Teclado.pedirTexto("Nombre (o parte): ");
        List<Cliente> encontrados = clienteRepo.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            log.warn("[!] Ningún cliente contiene \"{}\".", texto);
            return null;
        }
        if (encontrados.size() == 1) {
            return encontrados.get(0);
        }
        log.info("=== {} coincidencias ===", encontrados.size());
        encontrados.forEach(c -> log.info("  #{} {} ({})", c.getIdCliente(), c.getNombre(), c.getDni()));
        int id = Teclado.pedirEntero("Id del cliente que buscas: ", 1);
        return encontrados.stream()
                .filter(c -> c.getIdCliente() == id)
                .findFirst()
                .orElseGet(() -> {
                    log.warn("[!] Ese id no está en la lista anterior.");
                    return null;
                });
    }

    private Cliente buscarClientePorId() {
        int id = Teclado.pedirEntero("Id del cliente: ", 1);
        Cliente cliente = clienteRepo.buscarPorId(id);
        if (cliente == null) {
            log.warn("[!] No hay ningún cliente con id {}.", id);
        }
        return cliente;
    }

    // Pide líneas hasta que el usuario introduce 0 como id. Cada línea se valida:
    // que el producto exista y que la cantidad no supere el stock actual.
    private List<NuevaLinea> pedirLineas() {
        List<NuevaLinea> lineas = new ArrayList<>();
        int idProducto;
        do {
            idProducto = Teclado.pedirEntero("Id del producto (0 = terminar): ", 0);
            if (idProducto == 0)
                break;

            Producto p = productoRepo.buscarPorId(idProducto);
            if (p == null) {
                log.warn("[!] No existe ningún producto con id {}.", idProducto);
                continue;
            }
            if (p.getStock() <= 0) {
                log.warn("[!] {} está sin stock.", p.getNombre());
                continue;
            }
            int cantidad = Teclado.pedirEntero("Cantidad de " + p.getNombre() + ": ", 1);
            if (cantidad > p.getStock()) {
                log.warn("[!] Solo quedan {} unidades.", p.getStock());
                continue;
            }
            lineas.add(new NuevaLinea(idProducto, cantidad));
            log.info("[OK] Añadido: {} x {} ({} € + {}% IVA)",
                    cantidad, p.getNombre(), p.getPrecio(), p.getTipoIva().stripTrailingZeros().toPlainString());
        } while (true);
        return lineas;
    }

    // Solo para enseñar el total antes de confirmar. No se guarda.
    private BigDecimal calcularTotalProvisional(List<NuevaLinea> lineas) {
        Factura f = new Factura(0, "", "");
        for (NuevaLinea nl : lineas) {
            Producto p = productoRepo.buscarPorId(nl.idProducto());
            f.agregarLinea(new LineaFactura(
                    p.getIdProducto(), p.getNombre(), nl.cantidad(),
                    p.getPrecio(), p.getTipoIva()));
        }
        return f.calcularTotal();
    }

    private void opcionVerFactura() {
        int id = Teclado.pedirEntero("Id de la factura: ", 1);
        servicio.verFactura(id).match(
                this::imprimirFactura,
                error -> log.warn("[!] {}", error.mensaje()));
    }

    private void opcionListarTodas() {
        List<Factura> facturas = servicio.listarTodas();
        if (facturas.isEmpty()) {
            log.warn("[!] No hay facturas todavía.");
            return;
        }
        log.info("=== FACTURAS ({}) ===", facturas.size());
        facturas.forEach(f -> log.info(
                "Factura #{} | {} | {} | {} €",
                f.getIdFactura(), f.getFecha(), f.getNombreCliente(), f.getTotal()));
    }

    private void opcionListarPorCliente() {
        Cliente cliente = pedirCliente();
        if (cliente == null) return;
        List<Factura> lista = servicio.listarPorCliente(cliente.getIdCliente()).orElseThrow();
        if (lista.isEmpty()) {
            log.warn("[!] {} no tiene facturas.", cliente.getNombre());
            return;
        }
        BigDecimal gastado = lista.stream()
                .map(Factura::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        log.info("=== FACTURAS DE {} ({}) ===", cliente.getNombre(), lista.size());
        lista.forEach(f -> log.info(
                "Factura #{} | {} | {} €",
                f.getIdFactura(), f.getFecha(), f.getTotal()));
        log.info("Total gastado: {} €", gastado);
    }

    private void opcionTotalFacturado() {
        int cuantas = servicio.listarTodas().size();
        BigDecimal total = servicio.totalFacturado();
        log.info("Facturas: {} | Total facturado: {} €", cuantas, total);
    }

    // Formato "ticket": emisor, cabecera, líneas, desglose de IVA y total.
    private void imprimirFactura(Factura f) {
        System.out.println();
        System.out.println(Empresa.NOMBRE + "  ·  CIF: " + Empresa.CIF);
        System.out.println(Empresa.DIRECCION + ", " + Empresa.CP + " " + Empresa.CIUDAD);
        System.out.println(Empresa.EMAIL);
        System.out.println();
        System.out.println("===== FACTURA #" + f.getIdFactura() + " =====");
        System.out.println("Fecha:   " + f.getFecha());
        System.out.println("Cliente: " + f.getNombreCliente() + " (" + f.getDniCliente() + ")");
        f.getLineas().forEach(System.out::println);
        // Desglose por tipo de IVA.
        Map<BigDecimal, Factura.Tramo> tramos = f.calcularTramos();
        tramos.forEach((tipo, t) -> System.out.printf(
                "  Base %s%%: %s €  |  IVA %s%%: %s €%n",
                tipo.stripTrailingZeros().toPlainString(), t.getBase(),
                tipo.stripTrailingZeros().toPlainString(), t.getIva()));
        System.out.println("TOTAL: " + f.getTotal() + " €");
    }
}
