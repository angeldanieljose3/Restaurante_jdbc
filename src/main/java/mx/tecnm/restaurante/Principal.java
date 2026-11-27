package mx.tecnm.restaurante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.ClienteDAO;
import mx.tecnm.restaurante.dao.ProductoDAO;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Cliente;
import mx.tecnm.restaurante.model.Producto;

public class Principal {
    
    public static void main(String[] args) {
    // primeraConsulta();
    // probarObtenerTodos();
    // probarObtenerDisponibles();   
    // probarBuscarPorId(); 
    // probarClientes();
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
}