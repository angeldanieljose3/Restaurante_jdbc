/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import mx.tecnm.restaurante.controller.ClienteController;
import mx.tecnm.restaurante.controller.ErrorAplicacion;
import mx.tecnm.restaurante.controller.PedidoController;
import mx.tecnm.restaurante.controller.ProductoController;
import mx.tecnm.restaurante.model.Cliente;
import mx.tecnm.restaurante.model.DetallePedido;
import mx.tecnm.restaurante.model.HistorialEstado;
import mx.tecnm.restaurante.model.Pedido;
import mx.tecnm.restaurante.model.Producto;

public class MenuConsola {

    private final Scanner entrada = new Scanner(System.in);
    private final ProductoController productoController = new ProductoController();
    private final ClienteController clienteController = new ClienteController();
    private final PedidoController pedidoController = new PedidoController();

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Opcion: ");
            try {
                ejecutar(opcion);
            } catch (ErrorAplicacion e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 0);
        System.out.println("Hasta luego.");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("=================================");
        System.out.println("      SISTEMA RESTAURANTE");
        System.out.println("=================================");
        System.out.println("1. Listar productos");
        System.out.println("2. Listar productos disponibles");
        System.out.println("3. Buscar producto por ID");
        System.out.println("4. Registrar cliente");
        System.out.println("5. Consultar pedidos");
        System.out.println("6. Crear pedido");
        System.out.println("7. Consultar total de pedido");
        System.out.println("8. Cambiar estado de pedido");
        System.out.println("9. Consultar historial");
        System.out.println("0. Salir");
    }

    private void ejecutar(int opcion) throws ErrorAplicacion {
        switch (opcion) {
            case 1 -> listarProductos(productoController.listarTodos());
            case 2 -> listarProductos(productoController.listarDisponibles());
            case 3 -> buscarProducto();
            case 4 -> registrarCliente();
            case 5 -> consultarPedidos();
            case 6 -> crearPedido();
            case 7 -> consultarTotal();
            case 8 -> cambiarEstado();
            case 9 -> consultarHistorial();
            case 0 -> { }
            default -> System.out.println("Opcion no valida.");
        }
    }

    private void listarProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No hay productos.");
            return;
        }
        for (Producto producto : productos) {
            System.out.println(producto);
        }
    }

    private void buscarProducto() throws ErrorAplicacion {
        int id = leerEntero("ID del producto: ");
        System.out.println(productoController.buscarPorId(id));
    }

    private void registrarCliente() throws ErrorAplicacion {
        String nombre = leerTexto("Nombre: ");
        String paterno = leerTexto("Apellido paterno: ");
        String materno = leerTexto("Apellido materno (opcional): ");
        String telefono = leerTexto("Telefono (opcional): ");
        String correo = leerTexto("Correo: ");

        Cliente cliente = clienteController.registrar(nombre, paterno, materno, telefono, correo);
        System.out.println("Cliente registrado: " + cliente);
    }

    private void consultarPedidos() throws ErrorAplicacion {
        List<Pedido> pedidos = pedidoController.listarPedidos();
        System.out.println("Total de pedidos: " + pedidos.size());
        for (Pedido pedido : pedidos) {
            System.out.println(pedido);
        }
    }

    private void crearPedido() throws ErrorAplicacion {
        int idCliente = leerEntero("ID del cliente: ");
        int idEmpleado = leerEntero("ID del empleado que atiende: ");

        List<DetallePedido> detalles = new ArrayList<>();
        while (true) {
            int idProducto = leerEntero("ID del producto (0 para terminar): ");
            if (idProducto == 0) {
                break;
            }
            int cantidad = leerEntero("Cantidad: ");
            detalles.add(new DetallePedido(idProducto, cantidad));
        }

        int idPedido = pedidoController.crearPedido(idCliente, idEmpleado, detalles);
        System.out.println("Pedido " + idPedido + " registrado. Total: $"
                + pedidoController.obtenerTotal(idPedido));
    }

    private void consultarTotal() throws ErrorAplicacion {
        int idPedido = leerEntero("ID del pedido: ");
        System.out.println("Total del pedido " + idPedido + ": $"
                + pedidoController.obtenerTotal(idPedido));
    }

    private void cambiarEstado() throws ErrorAplicacion {
        int idPedido = leerEntero("ID del pedido: ");
        String estado = leerTexto(
                "Nuevo estado (PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO): ")
                .toUpperCase();

        pedidoController.cambiarEstado(idPedido, estado);
        System.out.println("Estado actualizado a " + estado + ".");
    }

    private void consultarHistorial() throws ErrorAplicacion {
        int idPedido = leerEntero("ID del pedido: ");
        List<HistorialEstado> historial = pedidoController.obtenerHistorial(idPedido);

        if (historial.isEmpty()) {
            System.out.println("El pedido " + idPedido + " no tiene historial.");
            return;
        }
        for (HistorialEstado cambio : historial) {
            System.out.println(cambio);
        }
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) {
                return 0;
            }
            try {
                return Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Escribe un numero entero.");
            }
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "";
    }
}