package dao;

import connection.ConexionBD;
import model.Venta;
import model.VentaDetallada;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    private static final String SELECT_DETALLE = """
            SELECT v.id, v.fecha, c.nombre, c.dni, m.marca, m.modelo, v.cantidad, v.total
            FROM ventas v
            INNER JOIN clientes c ON v.id_cliente = c.id
            INNER JOIN motos m ON v.id_moto = m.id
            """;

    public boolean insertar(Venta venta) throws SQLException {
        String sql = "INSERT INTO ventas (fecha, id_cliente, id_moto, cantidad, total) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setObject(1, venta.getFecha());
            ps.setInt(2, venta.getIdCliente());
            ps.setInt(3, venta.getIdMoto());
            ps.setInt(4, venta.getCantidad());
            ps.setBigDecimal(5, venta.getTotal());
            return ps.executeUpdate() == 1;
        }
    }

    public List<VentaDetallada> listarVentasDetalladas() throws SQLException {
        return listar(null);
    }

    public List<VentaDetallada> listarVentasPorCliente(int idCliente) throws SQLException {
        return listar(idCliente);
    }

    private List<VentaDetallada> listar(Integer idCliente) throws SQLException {
        String filtro = idCliente == null ? "" : "WHERE v.id_cliente = ? ";
        String sql = SELECT_DETALLE + filtro + "ORDER BY v.fecha DESC, v.id DESC";
        List<VentaDetallada> ventas = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.add(new VentaDetallada(rs.getInt("id"), rs.getDate("fecha").toLocalDate(),
                            rs.getString("nombre"), rs.getString("dni"), rs.getString("marca"),
                            rs.getString("modelo"), rs.getInt("cantidad"), rs.getBigDecimal("total")));
                }
            }
        }
        return ventas;
    }
}
