/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.ClienteDAO;
import mx.tecnm.restaurante.model.Cliente;

public class ClienteController {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public Cliente registrar(String nombre, String apellidoPaterno, String apellidoMaterno,
        String telefono, String correo) throws ErrorAplicacion {
        if (nombre.isBlank() || apellidoPaterno.isBlank() || correo.isBlank()) {
            throw new ErrorAplicacion("El nombre, el apellido paterno y el correo son obligatorios.");
        }
        if (!correo.contains("@")) {
            throw new ErrorAplicacion("El correo no tiene un formato valido.");
        }

        Cliente cliente = new Cliente(nombre, apellidoPaterno,
                vacioANulo(apellidoMaterno), vacioANulo(telefono), correo);
        try {
            return clienteDAO.insertar(cliente);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
    
    public List<Cliente> listarTodos() throws ErrorAplicacion {
        try {
            return clienteDAO.obtenerTodos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    // Si el texto tiene @ busca por correo; si es un número, por ID
       // Número entero: busca por ID. Cualquier otro texto: clientes cuyo correo lo contenga.
    public List<Cliente> buscar(String texto) throws ErrorAplicacion {
        String criterio = (texto == null) ? "" : texto.trim();
        if (criterio.isEmpty()) {
            throw new ErrorAplicacion("Escribe un ID o parte del correo.");
        }
        try {
            List<Cliente> resultado;
            if (criterio.matches("\\d{1,9}")) {
                Cliente cliente = clienteDAO.buscarPorId(Integer.parseInt(criterio));
                resultado = (cliente == null) ? List.of() : List.of(cliente);
            } else {
                resultado = clienteDAO.buscarPorTexto(criterio);
            }
            if (resultado.isEmpty()) {
                throw new ErrorAplicacion("Escribe un ID, un nombre, un apellido o parte del correo.\".");
            }
            return resultado;
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    private String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto;
    }
}