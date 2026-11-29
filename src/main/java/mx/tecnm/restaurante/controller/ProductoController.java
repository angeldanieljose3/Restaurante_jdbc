/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.ProductoDAO;
import mx.tecnm.restaurante.model.Producto;

public class ProductoController {

    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Producto> listarTodos() throws ErrorAplicacion {
        try {
            return productoDAO.obtenerTodos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public List<Producto> listarDisponibles() throws ErrorAplicacion {
        try {
            return productoDAO.obtenerDisponibles();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public Producto buscarPorId(int id) throws ErrorAplicacion {
        try {
            Producto producto = productoDAO.buscarPorId(id);
            if (producto == null) {
                throw new ErrorAplicacion("No existe un producto con el id " + id);
            }
            return producto;
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
    
    // Si el texto es un número busca por ID; si no, busca por nombre
    public List<Producto> buscar(String texto) throws ErrorAplicacion {
        String criterio = texto.trim();
        try {
            int id = Integer.parseInt(criterio);
            return List.of(buscarPorId(id));
        } catch (NumberFormatException e) {
            try {
                List<Producto> encontrados = productoDAO.buscarPorNombre(criterio);
                if (encontrados.isEmpty()) {
                    throw new ErrorAplicacion("No se encontraron productos con \"" + criterio + "\"");
                }
                return encontrados;
            } catch (SQLException ex) {
                throw ErrorAplicacion.desde(ex);
            }
        }
    }

    public void cambiarDisponibilidad(int idProducto, boolean disponible) throws ErrorAplicacion {
        try {
            if (!productoDAO.actualizarDisponibilidad(idProducto, disponible)) {
                throw new ErrorAplicacion("No existe un producto con el id " + idProducto);
            }
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }    
}