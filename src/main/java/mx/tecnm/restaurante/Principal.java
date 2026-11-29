package mx.tecnm.restaurante;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.ClienteDAO;
import mx.tecnm.restaurante.dao.PedidoDAO;
import mx.tecnm.restaurante.dao.ProductoDAO;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Cliente;
import mx.tecnm.restaurante.model.DetallePedido;
import mx.tecnm.restaurante.model.HistorialEstado;
import mx.tecnm.restaurante.model.Pedido;
import mx.tecnm.restaurante.model.Producto;
import mx.tecnm.restaurante.service.PedidoService;
import mx.tecnm.restaurante.ui.MenuConsola;
import javax.swing.UIManager;
import mx.tecnm.restaurante.ui.VentanaPrincipal;

public class Principal {
    
    public static void main(String[] args) {
    // primeraConsulta();
    // probarObtenerTodos();
    // probarObtenerDisponibles();   
    // probarBuscarPorId(); 
    // probarClientes();
    // probarActualizarDisponibilidad();
    // probarObtenerPedidos();
    // probarObtenerTotal();
    // probarCambioEstado();
    // probarTransaccion();
    // new MenuConsola().iniciar();   // El menu de preubas de la pratica 9
    
    try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.err.println("No se pudo aplicar el tema: " + e.getMessage());
        }
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
    
    public static void primeraConsulta() {
        String sql = """
                SELECT
                    id_producto,
                    nombre,
                    precio,
                    disponibilidad
                FROM restaurante.producto
                ORDER BY nombre
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            
            System.out.println("= = = = Primera consulta - parte 10 = = = = ");

            while (resultSet.next()) {
                System.out.println(
                        resultSet.getInt("id_producto")
                        + " - " + resultSet.getString("nombre")
                        + " - $" + resultSet.getBigDecimal("precio"));
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        }
    }
    
    public static void  probarObtenerTodos() {
    ProductoDAO productoDAO = new ProductoDAO();

    System.out.println("= = = = Probar obtener todos - parte 15 = = = = ");

                
    try {
        List<Producto> productos = productoDAO.obtenerTodos();
        for (Producto producto : productos) {
            System.out.println(producto);
        }
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }
    }
    
    private static void probarObtenerDisponibles() {
    System.out.println("= = = =  Productos disponibles - parte 16= = = = ");
    try {
        for (Producto producto : new ProductoDAO().obtenerDisponibles()) {
            System.out.println(producto);
        }
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }
}

    private static void probarBuscarPorId() {
    
    System.out.println("= = = =  Bsucar por Id - parte 17= = = = ");
    ProductoDAO productoDAO = new ProductoDAO();
    int[] ids = {1, 99999};   // un id que existe y uno que no

    for (int id : ids) {
        try {
            Producto producto = productoDAO.buscarPorId(id);
            System.out.println("Buscar " + id + ": "
                    + (producto != null ? producto : "no existe"));
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        }
    }
}

    private static void probarClientes() {
    ClienteDAO clienteDAO = new ClienteDAO();
    long marca = System.currentTimeMillis();
    String correo = "prueba.jdbc." + marca + "@example.com";

    //  registro correcto
    try {
        Cliente cliente = new Cliente("Prueba", "Jdbc", "Uno",
                String.format("951%07d", marca % 10_000_000), correo);
        clienteDAO.insertar(cliente);
        System.out.println("Cliente registrado: " + cliente);
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }

    // mismo correo, teléfono distinto
    try {
        Cliente repetido = new Cliente("Prueba", "Jdbc", "Dos",
                String.format("952%07d", marca % 10_000_000), correo);
        clienteDAO.insertar(repetido);
        System.out.println("Cliente registrado: " + repetido);
    } catch (SQLException e) {
        if ("23505".equals(e.getSQLState())) {
            System.out.println("No se pudo registrar: ya existe un cliente con ese correo o teléfono.");
        } else {
            System.out.println("Error de base de datos.");
        }
        System.err.println("Detalle técnico -> SQLState: " + e.getSQLState()
                + " | " + e.getMessage());
    }
}

    private static void probarActualizarDisponibilidad() {
    ProductoDAO productoDAO = new ProductoDAO();
    int id = 1;

    try {
        Producto antes = productoDAO.buscarPorId(id);
        if (antes == null) {
            System.out.println("El producto " + id + " no existe");
            return;
        }
        System.out.println("Antes:   " + antes);

        boolean nuevoValor = !antes.isDisponible();
        boolean actualizado = productoDAO.actualizarDisponibilidad(id, nuevoValor);
        System.out.println("¿Se actualizó?: " + actualizado);
        System.out.println("Después: " + productoDAO.buscarPorId(id));

        // Se restaura el valor original para no alterar los datos
        productoDAO.actualizarDisponibilidad(id, antes.isDisponible());
        System.out.println("Restaurado: " + productoDAO.buscarPorId(id));

        // Producto que no existe
        boolean resultado = productoDAO.actualizarDisponibilidad(99999, true);
        System.out.println("Actualizar el producto 99999: "
                + (resultado ? "actualizado" : "0 filas, no existe"));
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }
}

    private static void probarObtenerPedidos() {
    try {
        List<Pedido> pedidos = new PedidoDAO().obtenerPedidos();
        System.out.println("Total de pedidos: " + pedidos.size());

        for (Pedido pedido : pedidos.subList(0, Math.min(10, pedidos.size()))) {
            System.out.println(pedido);
        }
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }
}
    
    private static void probarObtenerTotal() {
    PedidoDAO pedidoDAO = new PedidoDAO();

    try {
        List<Pedido> pedidos = pedidoDAO.obtenerPedidos();

        for (Pedido pedido : pedidos.subList(0, Math.min(3, pedidos.size()))) {
            BigDecimal calculado = pedidoDAO.obtenerTotal(pedido.getId());
            boolean coincide = pedido.getTotal().compareTo(calculado) == 0;
            System.out.println("Pedido " + pedido.getId()
                    + " | total guardado: $" + pedido.getTotal()
                    + " | total de la función: $" + calculado
                    + " | coincide: " + coincide);
        }

        System.out.println("Pedido 99999 | total de la función: $"
                + pedidoDAO.obtenerTotal(99999));
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }
}
    
    private static void probarCambioEstado() {
    int idPedido = 206;   // cambia por el id de tu pedido de prueba
    PedidoDAO pedidoDAO = new PedidoDAO();

    // Partes 31 y 32: flujo válido y consulta del historial
    try {
        for (String estado : new String[]{"EN_PREPARACION", "LISTO", "ENTREGADO"}) {
            pedidoDAO.cambiarEstado(idPedido, estado);
            System.out.println("Cambiado a " + estado);
        }

        System.out.println("--- Historial del pedido " + idPedido + " ---");
        for (HistorialEstado h : pedidoDAO.obtenerHistorial(idPedido)) {
            System.out.println(h);
        }
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }

    // Parte 33: ENTREGADO -> PENDIENTE debe ser rechazado
    try {
        pedidoDAO.cambiarEstado(idPedido, "PENDIENTE");
        System.out.println("Se permitió un cambio inválido");
    } catch (SQLException e) {
        System.out.println("Cambio rechazado: " + mensajeUsuario(e));
        System.err.println("Detalle técnico -> SQLState: " + e.getSQLState()
                + " | " + e.getMessage());
    }
}

    // Deja solo la primera línea del error de PostgreSQL, sin "ERROR:" ni el rastro técnico
    private static String mensajeUsuario(SQLException e) {
    String mensaje = e.getMessage();
    int salto = mensaje.indexOf('\n');
    if (salto > 0) {
        mensaje = mensaje.substring(0, salto);
    }
    return mensaje.replaceFirst("^ERROR:\\s*", "");
}
    
    private static void probarTransaccion() {
    PedidoService servicio = new PedidoService();
    PedidoDAO pedidoDAO = new PedidoDAO();
    int idCliente = 1;
    int idEmpleado = 1;

    // Caso 7: pedido correcto -> COMMIT
    try {
        int id = servicio.registrarPedido(idCliente, idEmpleado, "Prueba JDBC transaccion",
                List.of(new DetallePedido(1, 2), new DetallePedido(5, 1)));
        System.out.println("Pedido " + id + " registrado. Total: $" + pedidoDAO.obtenerTotal(id));
    } catch (SQLException e) {
        System.err.println("Error de base de datos: " + e.getMessage());
    }

    // Caso 8: producto 1 con cantidad 2 y producto 2 con cantidad 0 -> ROLLBACK
    try {
        int id = servicio.registrarPedido(idCliente, idEmpleado, "Prueba JDBC rollback",
                List.of(new DetallePedido(1, 2), new DetallePedido(2, 0)));
        System.out.println("Pedido " + id + " registrado, no debió ocurrir");
    } catch (SQLException e) {
        System.out.println("Pedido NO registrado (rollback). SQLState: " + e.getSQLState());
        System.out.println("Detalle: " + e.getMessage().split("\n")[0]);
    }
}
}