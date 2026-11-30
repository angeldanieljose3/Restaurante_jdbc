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
import mx.tecnm.restaurante.model.HistorialEstado;
import mx.tecnm.restaurante.model.Pedido;

public class PedidoDAO {

    public List<Pedido> obtenerPedidos() throws SQLException {
        String sql = """
                SELECT p.id_pedido,
                       COALESCE(c.nombre || ' ' || c.apellido_paterno,
                                'Venta de mostrador') AS cliente,
                       (p.fecha + p.hora) AS fecha_hora,
                       p.estado,
                       p.total
                FROM restaurante.pedido p
                LEFT JOIN restaurante.cliente c ON c.id_cliente = p.id_cliente
                ORDER BY p.id_pedido
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                pedidos.add(new Pedido(
                        resultSet.getInt("id_pedido"),
                        resultSet.getString("cliente"),
                        resultSet.getObject("fecha_hora", LocalDateTime.class),
                        resultSet.getString("estado"),
                        resultSet.getBigDecimal("total")));
            }
        }
        return pedidos;
    }
    
    public boolean existe(int idPedido) throws SQLException {
        String sql = "SELECT 1 FROM restaurante.pedido WHERE id_pedido = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
    
    public BigDecimal obtenerTotal(int idPedido) throws SQLException {
        String sql = "SELECT restaurante.calcular_total_pedido(?) AS total";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("total");
                }
                return BigDecimal.ZERO;
            }
        }
    }
    
    public void cambiarEstado(int idPedido, String nuevoEstado) throws SQLException {
        String sql = "CALL restaurante.cambiar_estado_pedido(?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             CallableStatement statement = connection.prepareCall(sql)) {

            statement.setInt(1, idPedido);
            statement.setString(2, nuevoEstado);
            statement.execute();
        }
    }

    public List<HistorialEstado> obtenerHistorial(int idPedido) throws SQLException {
        String sql = """
                SELECT id_historial, id_pedido, estado_anterior,
                       estado_nuevo, fecha_cambio
                FROM restaurante.historial_estado_pedido
                WHERE id_pedido = ?
                ORDER BY fecha_cambio, id_historial
                """;

        List<HistorialEstado> historial = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    historial.add(new HistorialEstado(
                            resultSet.getInt("id_historial"),
                            resultSet.getInt("id_pedido"),
                            resultSet.getString("estado_anterior"),
                            resultSet.getString("estado_nuevo"),
                            resultSet.getObject("fecha_cambio", LocalDateTime.class)));
                }
            }
        }
        return historial;
    }
    
    // Pedidos que aún no tienen pago y no están cancelados
    public List<Pedido> obtenerSinPago() throws SQLException {
        String sql = """
                SELECT p.id_pedido,
                       COALESCE(c.nombre || ' ' || c.apellido_paterno,
                                'Venta de mostrador') AS cliente,
                       (p.fecha + p.hora) AS fecha_hora,
                       p.estado,
                       p.total
                FROM restaurante.pedido p
                LEFT JOIN restaurante.cliente c ON c.id_cliente = p.id_cliente
                WHERE p.estado <> 'CANCELADO'
                  AND NOT EXISTS (SELECT 1 FROM restaurante.pago pg
                                  WHERE pg.id_pedido = p.id_pedido)
                ORDER BY p.id_pedido DESC
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                pedidos.add(new Pedido(
                        resultSet.getInt("id_pedido"),
                        resultSet.getString("cliente"),
                        resultSet.getObject("fecha_hora", LocalDateTime.class),
                        resultSet.getString("estado"),
                        resultSet.getBigDecimal("total")));
            }
        }
        return pedidos;
    }

    // Total histórico: usa los precios guardados en el detalle del pedido
    public BigDecimal obtenerTotalHistorico(int idPedido) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(cantidad * precio_unitario), 0) AS total
                FROM restaurante.detalle_pedido
                WHERE id_pedido = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPedido);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getBigDecimal("total");
            }
        }
    }
    
    // Recibe la Connection de la transacción: no abre ni cierra conexiones
    public int insertar(Connection connection, int idCliente, int idEmpleado,
        String observaciones) throws SQLException {
        String sql = """
                INSERT INTO restaurante.pedido
                    (id_cliente, id_empleado, fecha, hora, total, estado, observaciones)
                VALUES (?, ?, CURRENT_DATE, CURRENT_TIME, 0, 'PENDIENTE', ?)
                RETURNING id_pedido
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idCliente);
            statement.setInt(2, idEmpleado);
            statement.setString(3, observaciones);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("id_pedido");
            }
        }
    }
    
    // Devuelve {número de pedidos, número de detalles} para verificar el rollback
    public int[] obtenerConteo() throws SQLException {
        String sql = """
                SELECT (SELECT COUNT(*) FROM restaurante.pedido) AS pedidos,
                       (SELECT COUNT(*) FROM restaurante.detalle_pedido) AS detalles
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            resultSet.next();
            return new int[]{resultSet.getInt("pedidos"), resultSet.getInt("detalles")};
        }
    }

    // Calcula el total con la función de la P8, dentro de la misma transacción
    public void actualizarTotal(Connection connection, int idPedido) throws SQLException {
        String sql = """
                UPDATE restaurante.pedido
                SET total = restaurante.calcular_total_pedido(?)
                WHERE id_pedido = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPedido);
            statement.setInt(2, idPedido);
            statement.executeUpdate();
        }
    }
}