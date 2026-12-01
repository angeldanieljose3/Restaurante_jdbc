/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Reporte;

public class ReporteDAO {

    private static final String SQL_POR_CLIENTE =
        "SELECT c.id_cliente AS \"ID\", "
      + "       c.nombre || ' ' || c.apellido_paterno || COALESCE(' ' || c.apellido_materno, '') AS \"Cliente\", "
      + "       COUNT(DISTINCT p.id_pedido) AS \"Pedidos\", "
      + "       COALESCE(SUM(d.cantidad * d.precio_unitario) FILTER (WHERE p.estado <> 'CANCELADO'), 0) AS \"Monto\" "
      + "FROM restaurante.cliente c "
      + "LEFT JOIN restaurante.pedido p ON p.id_cliente = c.id_cliente "
      + "LEFT JOIN restaurante.detalle_pedido d ON d.id_pedido = p.id_pedido "
      + "GROUP BY c.id_cliente, c.nombre, c.apellido_paterno, c.apellido_materno "
      + "ORDER BY \"Monto\" DESC, c.id_cliente";

    private static final String SQL_MAS_VENDIDOS =
        "SELECT pr.nombre AS \"Producto\", "
      + "       SUM(d.cantidad) AS \"Unidades\", "
      + "       SUM(d.cantidad * d.precio_unitario) AS \"Importe\" "
      + "FROM restaurante.detalle_pedido d "
      + "JOIN restaurante.pedido p ON p.id_pedido = d.id_pedido "
      + "JOIN restaurante.producto pr ON pr.id_producto = d.id_producto "
      + "WHERE p.estado <> 'CANCELADO' "
      + "GROUP BY pr.id_producto, pr.nombre "
      + "ORDER BY \"Unidades\" DESC, pr.nombre LIMIT 10";

    private static final String SQL_VENTAS_PERIODO =
        "SELECT p.fecha AS \"Fecha\", "
      + "       COUNT(DISTINCT p.id_pedido) AS \"Pedidos\", "
      + "       SUM(d.cantidad * d.precio_unitario) AS \"Ventas\" "
      + "FROM restaurante.pedido p "
      + "JOIN restaurante.detalle_pedido d ON d.id_pedido = p.id_pedido "
      + "WHERE p.estado <> 'CANCELADO' AND p.fecha BETWEEN ? AND ? "
      + "GROUP BY p.fecha ORDER BY p.fecha";

    private static final String SQL_POR_ESTADO =
        "SELECT p.estado AS \"Estado\", "
      + "       COUNT(DISTINCT p.id_pedido) AS \"Pedidos\", "
      + "       COALESCE(SUM(d.cantidad * d.precio_unitario), 0) AS \"Monto\" "
      + "FROM restaurante.pedido p "
      + "LEFT JOIN restaurante.detalle_pedido d ON d.id_pedido = p.id_pedido "
      + "GROUP BY p.estado ORDER BY \"Pedidos\" DESC, p.estado";

    public Reporte pedidosPorCliente() throws SQLException {
        return ejecutar(SQL_POR_CLIENTE);
    }

    public Reporte productosMasVendidos() throws SQLException {
        return ejecutar(SQL_MAS_VENDIDOS);
    }

    public Reporte ventasPorPeriodo(LocalDate desde, LocalDate hasta) throws SQLException {
        return ejecutar(SQL_VENTAS_PERIODO, desde, hasta);
    }

    public Reporte pedidosPorEstado() throws SQLException {
        return ejecutar(SQL_POR_ESTADO);
    }

    // Ejecuta cualquier consulta y la devuelve como encabezados + filas
    private Reporte ejecutar(String sql, Object... parametros) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                String[] columnas = new String[n];
                for (int i = 0; i < n; i++) {
                    columnas[i] = md.getColumnLabel(i + 1);
                }
                List<Object[]> filas = new ArrayList<>();
                while (rs.next()) {
                    Object[] fila = new Object[n];
                    for (int i = 0; i < n; i++) {
                        fila[i] = rs.getObject(i + 1);
                    }
                    filas.add(fila);
                }
                return new Reporte(columnas, filas);
            }
        }
    }
}