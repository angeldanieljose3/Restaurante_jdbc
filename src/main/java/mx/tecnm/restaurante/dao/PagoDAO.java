/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.dao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Pago;

public class PagoDAO {

    private static final String SELECT_BASE = """
            SELECT id_pago, id_pedido, metodo_pago, monto, fecha, estado
            FROM restaurante.pago
            """;

    public List<Pago> obtenerTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY id_pago DESC";

        List<Pago> pagos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                pagos.add(mapear(resultSet));
            }
        }
        return pagos;
    }

    // Un pedido tiene como máximo un pago (restricción UNIQUE)
    public Pago buscarPorPedido(int idPedido) throws SQLException {
        String sql = SELECT_BASE + "WHERE id_pedido = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapear(resultSet) : null;
            }
        }
    }

    // Usa el procedimiento de la P8, que valida pedido, monto y pago previo
    public void registrar(int idPedido, BigDecimal monto, String metodoPago) throws SQLException {
        String sql = "CALL restaurante.registrar_pago(?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setInt(1, idPedido);
            statement.setBigDecimal(2, monto);
            statement.setString(3, metodoPago);
            statement.execute();
        }
    }

    private Pago mapear(ResultSet resultSet) throws SQLException {
        return new Pago(
                resultSet.getInt("id_pago"),
                resultSet.getInt("id_pedido"),
                resultSet.getString("metodo_pago"),
                resultSet.getBigDecimal("monto"),
                resultSet.getObject("fecha", LocalDateTime.class),
                resultSet.getString("estado"));
    }
}