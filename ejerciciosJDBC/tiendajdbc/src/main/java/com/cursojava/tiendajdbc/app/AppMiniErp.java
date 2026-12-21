package com.cursojava.tiendajdbc.app;

import lombok.extern.slf4j.Slf4j;
import utils.Teclado;

// Menú raíz del Mini ERP. Delega en las tres apps ya existentes.
// Cada sub-app vive en su propio archivo y se puede ejecutar también sola
// (su main() sigue funcionando como entrada directa).
@Slf4j
public class AppMiniErp {

    public static void main(String[] args) {
        log.info("===== MINI ERP (MySQL) =====");
        int opcion;
        do {
            mostrarMenu();
            opcion = Teclado.pedirEntero("Elige una opción: ", 0, 3);
            switch (opcion) {
                case 1 -> AppGestionTienda.main();
                case 2 -> AppGestionClientes.main();
                case 3 -> AppGestionFacturas.main();
                case 0 -> log.info("[OK] ¡Hasta pronto!");
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== MENÚ PRINCIPAL =====");
        System.out.println("1. Productos");
        System.out.println("2. Clientes");
        System.out.println("3. Facturas");
        System.out.println("0. Salir");
    }
}
