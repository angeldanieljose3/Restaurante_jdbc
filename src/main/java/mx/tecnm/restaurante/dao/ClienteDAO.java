package mx.tecnm.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Cliente;

public class ClienteDAO {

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
}
