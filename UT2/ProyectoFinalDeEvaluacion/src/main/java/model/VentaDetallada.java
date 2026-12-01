package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VentaDetallada(int id, LocalDate fecha, String nombre, String dni,
                             String marca, String modelo, int cantidad, BigDecimal total) {
    @Override
    public String toString() {
        return "#%d | %s | %s (%s) | %s %s | %d uds. | %s €"
                .formatted(id, fecha, nombre, dni, marca, modelo, cantidad, total);
    }
}
