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
import mx.tecnm.restaurante.model.Empleado;

public class EmpleadoDAO {

    public List<Empleado> obtenerTodos() throws SQLException {
        String sql = """
                SELECT id_empleado, nombre, apellido_paterno, puesto
                FROM restaurante.empleado
                ORDER BY id_empleado
                """;

        List<Empleado> empleados = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                empleados.add(new Empleado(
                        resultSet.getInt("id_empleado"),
                        resultSet.getString("nombre"),
                        resultSet.getString("apellido_paterno"),
                        resultSet.getString("puesto")));
            }
        }
        return empleados;
    }
}