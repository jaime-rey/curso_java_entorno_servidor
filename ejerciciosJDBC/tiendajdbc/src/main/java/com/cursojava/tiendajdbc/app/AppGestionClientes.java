package com.cursojava.tiendajdbc.app;

import java.util.List;

import com.cursojava.tiendajdbc.dto.DatosCliente;
import com.cursojava.tiendajdbc.modelo.Cliente;
import com.cursojava.tiendajdbc.modelo.DniNie;
import com.cursojava.tiendajdbc.modelo.Email;
import com.cursojava.tiendajdbc.repositorio.ClienteRepository;
import com.cursojava.tiendajdbc.repositorio.JdbcClienteRepository;
import com.cursojava.tiendajdbc.servicio.ClienteServicio;
import com.cursojava.tiendajdbc.servicio.ErrorCliente;
import com.cursojava.tiendajdbc.util.Result;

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
            opcion = Teclado.pedirEntero("Elige una opción: ", 0, 7);

            switch (opcion) {
                case 1 -> opcionListar();
                case 2 -> opcionBuscarPorDni();
                case 3 -> opcionBuscarPorNombre();
                case 4 -> opcionBuscarPorId();
                case 5 -> opcionAlta();
                case 6 -> opcionModificar();
                case 7 -> opcionEliminar();
                case 0 -> log.info("[OK] ¡Hasta pronto!");
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----- MENÚ -----");
        System.out.println("1. Listar todos los clientes");
        System.out.println("2. Buscar un cliente por su DNI");
        System.out.println("3. Buscar clientes por nombre");
        System.out.println("4. Buscar un cliente por su id");
        System.out.println("5. Dar de alta un cliente");
        System.out.println("6. Modificar un cliente");
        System.out.println("7. Eliminar un cliente");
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

    private void opcionBuscarPorDni() {
        String dni = Teclado.pedirTexto("DNI o NIE: ");
        servicio.buscarPorDni(dni).ifPresentOrElse(
                c -> log.info("[OK] {}", c),
                () -> log.warn("[!] No existe ningún cliente con DNI {}.", dni));
    }

    private void opcionBuscarPorNombre() {
        String texto = Teclado.pedirTexto("Texto a buscar: ");
        List<Cliente> encontrados = servicio.buscarPorNombre(texto);
        if (encontrados.isEmpty()) {
            log.warn("[!] Ningún cliente contiene \"{}\".", texto);
            return;
        }
        log.info("=== Encontrados {} ===", encontrados.size());
        encontrados.forEach(c -> log.info("{}", c));
    }

    private void opcionAlta() {
        log.info("--- ALTA DE CLIENTE ---");
        DatosCliente datos = pedirDatos();
        Result<Cliente, ErrorCliente> resultado = servicio.alta(datos);
        resultado.match(
                c -> log.info("[OK] Guardado con id {}: {}", c.getIdCliente(), c),
                error -> log.warn("[X] {}", error.mensaje()));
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
        servicio.modificar(id, datos).match(
                c -> log.info("[OK] Actualizado: {}", c),
                error -> log.warn("[X] {}", error.mensaje()));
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
        String dni = Teclado.pedirTextoValidado(
                "DNI o NIE: ",
                "DNI/NIE inválido. Formato: 8 dígitos + letra, o X/Y/Z + 7 dígitos + letra. La letra tiene que ser la correcta.",
                DniNie::esValido);
        String email = Teclado.pedirTextoValidado(
                "Email: ",
                "Email inválido. Formato esperado: algo@algo.algo",
                Email::esValido);
        String telefono = Teclado.pedirTextoOpcional("Teléfono (Enter si no tiene): ");
        return new DatosCliente(nombre, dni, email, telefono);
    }
}
