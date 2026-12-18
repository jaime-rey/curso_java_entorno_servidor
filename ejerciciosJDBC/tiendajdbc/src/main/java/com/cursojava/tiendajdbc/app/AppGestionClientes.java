package com.cursojava.tiendajdbc.app;

import java.util.List;
import java.util.Optional;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcClienteRepository;
import com.cursojava.tiendajdbc.servicio.ClienteServicio;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Menú de consola para clientes. Mismo esquema que AppGestionTienda.
@Slf4j

public class AppGestionClientes {

    private final ClienteRepository repo;
    private final ClienteServicio servicio;

    public AppGestionClientes(ClienteRepository repo, ClienteServicio servicio) {
        this.repo = repo;
        this.servicio = servicio;
    }

    public static void main() {
        ClienteRepository repo = new JdbcClienteRepository();
        ClienteServicio servicio = new ClienteServicio(repo);
        new AppGestionClientes(repo, servicio).ejecutar();
    }

    public void ejecutar() {
        log.info("=== GESTOR DE CLIENTES (MySQL) ===");
        int opcion;
        do {
            mostrarMenu();
            opcion = Teclado.pedirEntero("Elige una opción: ", 0, 5);

            switch (opcion) {
                case 1 -> opcionListar();
                case 2 -> opcionBuscarPorId();
                case 3 -> opcionAlta();
                case 4 -> opcionModificar();
                case 5 -> opcionEliminar();
                case 0 -> log.info("[OK] ¡Hasta pronto!");
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----- MENÚ -----");
        System.out.println("1. Listar todos los clientes");
        System.out.println("2. Buscar un cliente por su id");
        System.out.println("3. Dar de alta un cliente");
        System.out.println("4. Modificar un cliente");
        System.out.println("5. Eliminar un cliente");
        System.out.println("0. Salir");
    }

    private void opcionListar() {
        List<Cliente> clientes = repo.listarTodos();
        if (clientes.isEmpty()) {
            log.warn("[!] No hay clientes todavía.");
            return;
        }
        log.info("=== CLIENTES ({}) ===", clientes.size());
        clientes.forEach(c -> log.info("{}", c));
    }

    private void opcionBuscarPorId() {
        int id = Teclado.pedirEntero("Id del cliente: ", 1);
        Cliente c = repo.buscarPorId(id);
        if (c == null) {
            log.warn("[!] No existe ningún cliente con id {}.", id);
        } else {
            log.info("[OK] {}", c);
        }
    }

    private void opcionAlta() {
        log.info("--- ALTA DE CLIENTE ---");
        DatosCliente datos = pedirDatos();
        Optional<Cliente> guardado = servicio.alta(datos);
        guardado.ifPresentOrElse(
                c -> log.info("[OK] Guardado con id {}: {}", c.getIdCliente(), c),
                () -> log.warn("[X] No se ha podido guardar (¿email duplicado?)."));
    }

    private void opcionModificar() {
        log.info("--- MODIFICAR CLIENTE ---");
        int id = Teclado.pedirEntero("Id del cliente: ", 1);
        Cliente actual = repo.buscarPorId(id);
        if (actual == null) {
            log.warn("[!] No existe ningún cliente con id {}.", id);
            return;
        }
        log.info("Ahora: {}", actual);
        DatosCliente datos = pedirDatos();
        Optional<Cliente> guardado = servicio.modificar(id, datos);
        guardado.ifPresentOrElse(
                c -> log.info("[OK] Actualizado: {}", c),
                () -> log.warn("[X] No se ha podido actualizar."));
    }

    private void opcionEliminar() {
        log.info("--- ELIMINAR CLIENTE ---");
        int id = Teclado.pedirEntero("Id del cliente: ", 1);
        Cliente c = repo.buscarPorId(id);
        if (c == null) {
            log.warn("[!] No existe ningún cliente con id {}.", id);
            return;
        }
        log.info("Vas a eliminar: {}", c);
        if (!Teclado.pedirSiNo("¿Seguro? (S/N): ")) {
            log.info("[!] Borrado cancelado.");
            return;
        }
        if (servicio.eliminar(id)) {
            log.info("[OK] Cliente {} eliminado.", id);
        } else {
            log.warn("[X] No se ha podido eliminar.");
        }
    }

    private DatosCliente pedirDatos() {
        String nombre = Teclado.pedirTexto("Nombre: ");
        String email = Teclado.pedirTexto("Email: ");
        String telefono = Teclado.pedirTextoOpcional("Teléfono (Enter si no tiene): ");
        return new DatosCliente(nombre, email, telefono);
    }
}
