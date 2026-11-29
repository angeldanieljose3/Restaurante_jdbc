/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.tecnm.restaurante.database.DatabaseConnection;
import mx.tecnm.restaurante.model.Producto;

public class ProductoDAO {
       
    private static final String SELECT_BASE = """
            SELECT p.id_producto, p.nombre, p.precio, p.disponibilidad,
                   c.nombre AS categoria
            FROM restaurante.producto p
            JOIN restaurante.categoria c ON c.id_categoria = p.id_categoria
            """;

    public List<Producto> obtenerTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.nombre";

        List<Producto> productos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                productos.add(mapear(resultSet));
            }
        }
        return productos;
    }
    
    public List<Producto> obtenerDisponibles() throws SQLException {
        String sql = SELECT_BASE + "WHERE p.disponibilidad = true ORDER BY p.nombre";

        List<Producto> productos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                productos.add(mapear(resultSet));
            }
        }
        return productos;
    }

    public Producto buscarPorId(int id) throws SQLException {
       String sql = SELECT_BASE + "WHERE p.id_producto = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapear(resultSet);
                }
                return null;
            }
        }
    }
    
    public List<Producto> buscarPorNombre(String texto) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.nombre ILIKE ? ORDER BY p.nombre";

        List<Producto> productos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + texto + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    productos.add(mapear(resultSet));
                }
            }
        }
        return productos;
    }
    
    public boolean actualizarDisponibilidad(int idProducto, boolean disponible)
            throws SQLException {
        String sql = """
                UPDATE restaurante.producto
                SET disponibilidad = ?
                WHERE id_producto = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, disponible);
            statement.setInt(2, idProducto);

            int filas = statement.executeUpdate();
            return filas > 0;
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Producto
    private Producto mapear(ResultSet resultSet) throws SQLException {
                return new Producto(
                resultSet.getInt("id_producto"),
                resultSet.getString("nombre"),
                resultSet.getBigDecimal("precio"),
                resultSet.getBoolean("disponibilidad"),
                resultSet.getString("categoria"));
    }
}