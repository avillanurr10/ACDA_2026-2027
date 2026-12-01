package main;

import connection.ConexionBD;
import model.Cliente;
import model.Moto;
import model.Venta;
import service.ClienteService;
import service.MotoService;
import service.VentaService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class App {
    private final Scanner entrada;
    private final MotoService motos = new MotoService();
    private final ClienteService clientes = new ClienteService();
    private final VentaService ventas = new VentaService();

    public App(Scanner entrada) {
        this.entrada = entrada;
    }

    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            new App(entrada).ejecutar();
        } catch (NoSuchElementException e) {
            System.out.println("\nFin de la entrada.");
        } finally {
            try {
                ConexionBD.cerrar();
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
        System.out.println("Hasta pronto.");
    }

    private void ejecutar() {
        while (true) {
            System.out.println("""

                    === CONCESIONARIO ===
                    1. Gestionar motos
                    2. Gestionar clientes
                    3. Gestionar ventas
                    0. Salir""");
            switch (leer("Opción")) {
                case "1" -> menuMotos();
                case "2" -> menuClientes();
                case "3" -> menuVentas();
                case "0" -> { return; }
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    private void menuMotos() {
        while (true) {
            System.out.println("""

                    === MOTOS ===
                    1. Alta
                    2. Listar motos
                    3. Buscar por ID
                    4. Actualizar precio y stock
                    5. Baja
                    0. Volver""");
            try {
                switch (leer("Opción")) {
                    case "1" -> {
                        Moto moto = new Moto(leer("Marca"), leer("Modelo"), entero("Cilindrada (cc)"),
                                decimal("Precio (€)"), entero("Stock"));
                        motos.alta(moto);
                        System.out.println("Moto dada de alta.");
                    }
                    case "2" -> mostrar(motos.listarTodas());
                    case "3" -> System.out.println(motos.buscarPorId(entero("ID de la moto")));
                    case "4" -> {
                        motos.actualizarPrecioYStock(entero("ID de la moto"), decimal("Nuevo precio (€)"),
                                entero("Nuevo stock"));
                        System.out.println("Precio y stock actualizados.");
                    }
                    case "5" -> {
                        motos.baja(entero("ID de la moto"));
                        System.out.println("Moto dada de baja.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | SQLException e) {
                mostrarError(e);
            }
        }
    }

    private void menuClientes() {
        while (true) {
            System.out.println("""

                    === CLIENTES ===
                    1. Alta
                    2. Listar clientes
                    3. Modificar datos
                    4. Baja
                    0. Volver""");
            try {
                switch (leer("Opción")) {
                    case "1" -> {
                        clientes.alta(leerCliente(0));
                        System.out.println("Cliente dado de alta.");
                    }
                    case "2" -> mostrar(clientes.listarTodos());
                    case "3" -> {
                        int id = entero("ID del cliente");
                        System.out.println(clientes.buscarPorId(id));
                        clientes.actualizar(leerCliente(id));
                        System.out.println("Cliente actualizado.");
                    }
                    case "4" -> {
                        clientes.baja(entero("ID del cliente"));
                        System.out.println("Cliente dado de baja.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | SQLException e) {
                mostrarError(e);
            }
        }
    }

    private void menuVentas() {
        while (true) {
            System.out.println("""

                    === VENTAS ===
                    1. Registrar venta
                    2. Listar ventas detalladas
                    3. Historial de un cliente
                    0. Volver""");
            try {
                switch (leer("Opción")) {
                    case "1" -> {
                        Venta venta = ventas.registrarVenta(entero("ID del cliente"),
                                entero("ID de la moto"), entero("Cantidad"));
                        System.out.println("Venta registrada. Total: " + venta.getTotal().toPlainString() + " €.");
                    }
                    case "2" -> mostrar(ventas.listarVentasDetalladas());
                    case "3" -> mostrar(ventas.listarVentasPorCliente(entero("ID del cliente")));
                    case "0" -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | SQLException e) {
                mostrarError(e);
            }
        }
    }

    private Cliente leerCliente(int id) {
        String nombre = leer("Nombre y apellidos");
        String dni = leer("DNI");
        String telefono = leer("Teléfono (opcional)");
        String correo = leer("Correo");
        return new Cliente(id, nombre, dni, telefono.isEmpty() ? null : telefono, correo);
    }

    private String leer(String mensaje) {
        System.out.print(mensaje + ": ");
        return entrada.nextLine().trim();
    }

    private int entero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leer(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido.");
            }
        }
    }

    private BigDecimal decimal(String mensaje) {
        while (true) {
            try {
                return new BigDecimal(leer(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Introduce un importe válido.");
            }
        }
    }

    private void mostrar(List<?> resultados) {
        if (resultados.isEmpty()) {
            System.out.println("No hay registros.");
        }
        resultados.forEach(System.out::println);
    }

    private void mostrarError(Exception error) {
        System.out.println("Error: " + error.getMessage());
    }
}
