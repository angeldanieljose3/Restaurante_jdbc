package mx.tecnm.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import mx.tecnm.restaurante.model.DetallePedido;

public class DetallePedidoDAO {

    // Recibe la Connection de la transacción: no abre ni cierra conexiones
    public void insertar(Connection connection, int idPedido, DetallePedido detalle)
            throws SQLException {
        String sql = """
                INSERT INTO restaurante.detalle_pedido
                    (id_pedido, id_producto, cantidad, precio_unitario, subtotal)
                SELECT ?, p.id_producto, ?, p.precio, ? * p.precio
                FROM restaurante.producto p
                WHERE p.id_producto = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPedido);
            statement.setInt(2, detalle.getCantidad());
            statement.setInt(3, detalle.getCantidad());
            statement.setInt(4, detalle.getIdProducto());

            int filas = statement.executeUpdate();
            if (filas == 0) {
                throw new SQLException(
                        "El producto " + detalle.getIdProducto() + " no existe", "P0002");
            }
        }
    }
}