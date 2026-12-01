package dao;

import connection.ConexionBD;
import model.Moto;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MotoDAO {
    private static final String SELECT = "SELECT id, marca, modelo, cilindrada, precio, stock FROM motos";

    public boolean insertar(Moto moto) throws SQLException {
        String sql = "INSERT INTO motos (marca, modelo, cilindrada, precio, stock) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setString(1, moto.getMarca());
            ps.setString(2, moto.getModelo());
            ps.setInt(3, moto.getCilindrada());
            ps.setBigDecimal(4, moto.getPrecio());
            ps.setInt(5, moto.getStock());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Moto> listarTodas() throws SQLException {
        List<Moto> resultados = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultados.add(leer(rs));
            }
        }
        return resultados;
    }

    public Moto buscarPorId(int id) throws SQLException {
        return buscarPorId(id, false);
    }

    public Moto buscarPorIdParaVenta(int id) throws SQLException {
        return buscarPorId(id, true);
    }

    private Moto buscarPorId(int id, boolean bloquear) throws SQLException {
        String sql = SELECT + " WHERE id = ?" + (bloquear ? " FOR UPDATE" : "");
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    public boolean actualizarPrecioYStock(int id, double nuevoPrecio, int nuevoStock) throws SQLException {
        return actualizarPrecioYStock(id, BigDecimal.valueOf(nuevoPrecio), nuevoStock);
    }

    public boolean actualizarPrecioYStock(int id, BigDecimal nuevoPrecio, int nuevoStock) throws SQLException {
        String sql = "UPDATE motos SET precio = ?, stock = ? WHERE id = ?";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoPrecio);
            ps.setInt(2, nuevoStock);
            ps.setInt(3, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizarStock(int id, int nuevoStock) throws SQLException {
        String sql = "UPDATE motos SET stock = ? WHERE id = ?";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM motos WHERE id = ?";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Moto leer(ResultSet rs) throws SQLException {
        return new Moto(rs.getInt("id"), rs.getString("marca"), rs.getString("modelo"),
                rs.getInt("cilindrada"), rs.getBigDecimal("precio"), rs.getInt("stock"));
    }
}
