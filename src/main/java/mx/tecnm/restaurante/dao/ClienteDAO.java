package mx.tecnm.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Cliente;

public class ClienteDAO {
    
        private static final String SELECT_BASE = """
            SELECT id_cliente, nombre, apellido_paterno, apellido_materno,
                   telefono, correo, estado
            FROM restaurante.cliente
            """;

    public Cliente insertar(Cliente cliente) throws SQLException {
        String sql = """
                INSERT INTO restaurante.cliente
                    (nombre, apellido_paterno, apellido_materno, telefono, correo, estado)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_cliente
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, cliente.getNombre());
            statement.setString(2, cliente.getApellidoPaterno());
            statement.setString(3, cliente.getApellidoMaterno());
            statement.setString(4, cliente.getTelefono());
            statement.setString(5, cliente.getCorreo());
            statement.setString(6, cliente.getEstado());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    cliente.setId(resultSet.getInt("id_cliente"));
                }
            }
        }
        return cliente;
    }
    
    public List<Cliente> obtenerTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY id_cliente";

        List<Cliente> clientes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                clientes.add(mapear(resultSet));
            }
        }
        return clientes;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE id_cliente = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapear(resultSet) : null;
            }
        }
    }

    public Cliente buscarPorCorreo(String correo) throws SQLException {
        String sql = SELECT_BASE + "WHERE lower(correo) = lower(?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, correo);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapear(resultSet) : null;
            }
        }
    }
    
        public List<Cliente> buscarPorTexto(String texto) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE concat_ws(' ', nombre, apellido_paterno, apellido_materno) ILIKE ? "
                + "OR correo ILIKE ? "
                + "ORDER BY id_cliente";

        List<Cliente> clientes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String patron = "%" + texto + "%";
            statement.setString(1, patron);
            statement.setString(2, patron);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    clientes.add(mapear(resultSet));
                }
            }
        }
        return clientes;
    }

    private Cliente mapear(ResultSet resultSet) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(resultSet.getInt("id_cliente"));
        cliente.setNombre(resultSet.getString("nombre"));
        cliente.setApellidoPaterno(resultSet.getString("apellido_paterno"));
        cliente.setApellidoMaterno(resultSet.getString("apellido_materno"));
        cliente.setTelefono(resultSet.getString("telefono"));
        cliente.setCorreo(resultSet.getString("correo"));
        cliente.setEstado(resultSet.getString("estado"));
        return cliente;
    }
}


