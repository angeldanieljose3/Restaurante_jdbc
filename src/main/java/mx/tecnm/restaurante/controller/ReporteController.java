/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.sql.SQLException;
import java.time.LocalDate;
import mx.tecnm.restaurante.dao.ReporteDAO;
import mx.tecnm.restaurante.model.Reporte;

public class ReporteController {

    private final ReporteDAO dao = new ReporteDAO();

    public Reporte pedidosPorCliente() throws ErrorAplicacion {
        try {
            return dao.pedidosPorCliente();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public Reporte productosMasVendidos() throws ErrorAplicacion{
        try {
            return dao.productosMasVendidos();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public Reporte ventasPorPeriodo(LocalDate desde, LocalDate hasta) throws ErrorAplicacion{
        if (desde == null || hasta == null) {
            throw new ErrorAplicacion("Indica la fecha inicial y la final.");
        }
        if (desde.isAfter(hasta)) {
            throw new ErrorAplicacion("La fecha inicial no puede ser posterior a la final.");
        }
        try {
            return dao.ventasPorPeriodo(desde, hasta);
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }

    public Reporte pedidosPorEstado() throws ErrorAplicacion{
        try {
            return dao.pedidosPorEstado();
        } catch (SQLException e) {
            throw ErrorAplicacion.desde(e);
        }
    }
}