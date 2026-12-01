/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.model;

import java.util.List;

public class Reporte {
    private final String[] columnas;
    private final List<Object[]> filas;

    public Reporte(String[] columnas, List<Object[]> filas) {
        this.columnas = columnas;
        this.filas = filas;
    }

    public String[] getColumnas() { return columnas; }
    public List<Object[]> getFilas() { return filas; }
}