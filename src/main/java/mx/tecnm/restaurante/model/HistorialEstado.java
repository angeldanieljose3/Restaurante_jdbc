package mx.tecnm.restaurante.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistorialEstado {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private int id;
    private int idPedido;
    private String estadoAnterior;
    private String estadoNuevo;
    private LocalDateTime fechaCambio;

    public HistorialEstado() { }

    public HistorialEstado(int id, int idPedido, String estadoAnterior,
                           String estadoNuevo, LocalDateTime fechaCambio) {
        this.id = id;
        this.idPedido = idPedido;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fechaCambio = fechaCambio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }

    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }

    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public LocalDateTime getFechaCambio() { return fechaCambio; }
    public void setFechaCambio(LocalDateTime fechaCambio) { this.fechaCambio = fechaCambio; }

    @Override
    public String toString() {
        String anterior = (estadoAnterior == null) ? "(inicio)" : estadoAnterior;
        return anterior + " -> " + estadoNuevo + " | " + fechaCambio.format(FORMATO);
    }
}