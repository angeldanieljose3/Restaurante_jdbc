/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import mx.tecnm.restaurante.dao.PagoDAO;
import mx.tecnm.restaurante.model.Pago;

public class PagoController {

    private final PagoDAO pagoDAO = new PagoDAO();

    public List<Pago> listarPagos() throws ErrorAplicacion {
        try {
            return pagoDAO.obtenerTodos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public List<Pago> buscarPorPedido(String texto) throws ErrorAplicacion {
        try {
            int idPedido = Integer.parseInt(texto.trim());
            Pago pago = pagoDAO.buscarPorPedido(idPedido);
            if (pago == null) {
                throw new ErrorAplicacion("El pedido " + idPedido + " no tiene un pago registrado.");
            }
            return List.of(pago);
        } catch (NumberFormatException e) {
            throw new ErrorAplicacion("Escribe el ID numérico del pedido.");
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public void registrarPago(int idPedido, String montoTexto, String metodoPago)
            throws ErrorAplicacion {
        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ErrorAplicacion("El monto debe ser un número, por ejemplo 150.00.");
        }
        if (monto.signum() <= 0) {
            throw new ErrorAplicacion("El monto debe ser mayor a 0.");
        }
        if (metodoPago == null || metodoPago.isBlank()) {
            throw new ErrorAplicacion("Selecciona un método de pago.");
        }

        try {
            pagoDAO.registrar(idPedido, monto, metodoPago);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
}