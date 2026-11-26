/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package mx.tecnm.restaurante;


import java.sql.Connection;
import java.sql.SQLException;
import mx.tecnm.restaurante.database.DatabaseConnection;

/**
 *
 * @author Usuario
 */
public class Principal {

    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("Conexion realizada correctamente");
            System.out.println("Usuario: " + connection.getMetaData().getUserName());
        } catch (SQLException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}
