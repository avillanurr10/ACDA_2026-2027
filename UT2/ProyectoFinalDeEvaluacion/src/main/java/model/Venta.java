package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Venta {
    private int id;
    private LocalDate fecha;
    private int idCliente;
    private int idMoto;
    private int cantidad;
    private BigDecimal total;

    public Venta(int id, LocalDate fecha, int idCliente, int idMoto, int cantidad, BigDecimal total) {
        this.id = id;
        this.fecha = fecha;
        this.idCliente = idCliente;
        this.idMoto = idMoto;
        this.cantidad = cantidad;
        this.total = total;
    }

    public Venta(LocalDate fecha, int idCliente, int idMoto, int cantidad, BigDecimal total) {
        this(0, fecha, idCliente, idMoto, cantidad, total);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdMoto() {
        return idMoto;
    }

    public void setIdMoto(int idMoto) {
        this.idMoto = idMoto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return "#%d | %s | Cliente: %d | Moto: %d | %d uds. | %s €".formatted(id, fecha, idCliente, idMoto, cantidad, total);
    }
}
