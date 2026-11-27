package mx.tecnm.restaurante.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pedido {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private String cliente;
    private LocalDateTime fechaHora;
    private String estado;
    private BigDecimal total;

    public Pedido() { }

    public Pedido(int id, String cliente, LocalDateTime fechaHora,
                  String estado, BigDecimal total) {
        this.id = id;
        this.cliente = cliente;
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    @Override
    public String toString() {
        return id + " | " + cliente + " | " + fechaHora.format(FORMATO)
                + " | " + estado + " | $" + total;
    }
}