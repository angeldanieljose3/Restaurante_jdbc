/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.PedidoDAO;
import mx.tecnm.restaurante.model.DetallePedido;
import mx.tecnm.restaurante.model.HistorialEstado;
import mx.tecnm.restaurante.model.Pedido;
import mx.tecnm.restaurante.service.PedidoService;
import mx.tecnm.restaurante.dao.EmpleadoDAO;
import mx.tecnm.restaurante.model.Empleado;

public class PedidoController {

    public record Conteo(int pedidos, int detalles) { }

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final PedidoService pedidoService = new PedidoService();

    public List<Pedido> listarPedidos() throws ErrorAplicacion {
        try {
            return pedidoDAO.obtenerPedidos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public int crearPedido(int idCliente, int idEmpleado, List<DetallePedido> detalles)
            throws ErrorAplicacion {
        try {
            return pedidoService.registrarPedido(
                    idCliente, idEmpleado, "Pedido registrado desde consola", detalles);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        } catch (IllegalArgumentException e) {
            throw new ErrorAplicacion(e.getMessage());
        }
    }

    public BigDecimal obtenerTotal(int idPedido) throws ErrorAplicacion {
        try {
            verificarExiste(idPedido);
            return pedidoDAO.obtenerTotal(idPedido);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public void cambiarEstado(int idPedido, String nuevoEstado) throws ErrorAplicacion {
        try {
            pedidoDAO.cambiarEstado(idPedido, nuevoEstado);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public List<HistorialEstado> obtenerHistorial(int idPedido) throws ErrorAplicacion {
        try {
            verificarExiste(idPedido);
            return pedidoDAO.obtenerHistorial(idPedido);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    private void verificarExiste(int idPedido) throws SQLException, ErrorAplicacion {
        if (!pedidoDAO.existe(idPedido)) {
            throw new ErrorAplicacion("No existe el pedido " + idPedido);
        }
    }
    
     public Conteo obtenerConteo() throws ErrorAplicacion {
        try {
            int[] valores = pedidoDAO.obtenerConteo();
            return new Conteo(valores[0], valores[1]);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
     
     public List<Pedido> listarSinPago() throws ErrorAplicacion {
        try {
            return pedidoDAO.obtenerSinPago();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public BigDecimal obtenerTotalHistorico(int idPedido) throws ErrorAplicacion {
        try {
            verificarExiste(idPedido);
            return pedidoDAO.obtenerTotalHistorico(idPedido);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public List<Empleado> listarEmpleados() throws ErrorAplicacion {
        try {
            return empleadoDAO.obtenerTodos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
}