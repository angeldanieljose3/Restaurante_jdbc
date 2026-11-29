/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mx.tecnm.restaurante.controller;

import java.sql.SQLException;

/**
 * Error con un mensaje apto para el usuario. El detalle técnico de la
 * SQLException se imprime en System.err solo mientras MOSTRAR_DETALLE_TECNICO sea true.
 */
public class ErrorAplicacion extends Exception {

    // Pon false en la entrega final para no mostrar detalles técnicos
    private static final boolean MOSTRAR_DETALLE_TECNICO = true;

    public ErrorAplicacion(String mensaje) {
        super(mensaje);
    }

    public static ErrorAplicacion desde(SQLException e) {
        if (MOSTRAR_DETALLE_TECNICO) {
            System.err.println("[Detalle tecnico] SQLState: " + e.getSQLState()
                    + " | codigo: " + e.getErrorCode()
                    + " | " + primeraLinea(e.getMessage()));
        }

        String estado = (e.getSQLState() == null) ? "" : e.getSQLState();
        String mensaje;
        switch (estado) {
            case "23505" -> {
                String detalle = (e.getMessage() == null) ? "" : e.getMessage();
                if (detalle.contains("correo")) {
                    mensaje = "Ya existe un registro con ese correo.";
                } else if (detalle.contains("telefono")) {
                    mensaje = "Ya existe un registro con ese teléfono.";
                } else {
                    mensaje = "Ya existe un registro con esos datos.";
                }
            }
            case "23514" -> mensaje = "Algun dato no cumple las reglas del sistema (por ejemplo, la cantidad debe ser mayor a 0).";
            case "23503" -> mensaje = "El registro hace referencia a un dato que no existe (cliente, empleado o producto).";
            case "23502" -> mensaje = "Falta un dato obligatorio.";
            case "P0001" -> mensaje = primeraLinea(e.getMessage()).replaceFirst("^ERROR:\\s*", "");
            case "P0002" -> mensaje = e.getMessage();
            case "42501" -> mensaje = "La cuenta de la aplicacion no tiene permiso para esta operacion.";
            default -> {
                if (estado.startsWith("08")) {
                    mensaje = "No se pudo conectar con la base de datos.";
                } else if (estado.isEmpty() && e.getMessage() != null
                        && e.getMessage().startsWith("Faltan variables")) {
                    mensaje = e.getMessage();
                } else {
                    mensaje = "Ocurrio un error en la base de datos.";
                }
            }
        }
        return new ErrorAplicacion(mensaje);
    }

    private static String primeraLinea(String texto) {
        if (texto == null) {
            return "";
        }
        int salto = texto.indexOf('\n');
        return (salto > 0) ? texto.substring(0, salto) : texto;
    }
}