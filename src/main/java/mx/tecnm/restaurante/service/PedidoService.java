/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.DetallePedidoDAO;
import mx.tecnm.restaurante.dao.PedidoDAO;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.DetallePedido;

public class PedidoService {

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final DetallePedidoDAO detallePedidoDAO = new DetallePedidoDAO();

    public int registrarPedido(int idCliente, int idEmpleado, String observaciones,
                               List<DetallePedido> detalles) throws SQLException {
        if (detalles == null || detalles.size() < 2) {
            throw new IllegalArgumentException("El pedido debe tener al menos dos productos");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            try {
                connection.setAutoCommit(false);

                int idPedido = pedidoDAO.insertar(connection, idCliente, idEmpleado, observaciones);
                for (DetallePedido detalle : detalles) {
                    detallePedidoDAO.insertar(connection, idPedido, detalle);
                }
                pedidoDAO.actualizarTotal(connection, idPedido);

                connection.commit();
                return idPedido;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}