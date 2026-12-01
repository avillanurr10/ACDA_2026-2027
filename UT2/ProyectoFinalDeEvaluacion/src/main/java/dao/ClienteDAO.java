package dao;

import connection.ConexionBD;
import model.Cliente;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private static final String SELECT = "SELECT id, nombre, dni, telefono, correo FROM clientes";

    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, dni, telefono, correo) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getDni());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> resultados = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultados.add(leer(rs));
            }
        }
        return resultados;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        return buscarPorId(id, false);
    }

    public Cliente buscarPorIdParaVenta(int id) throws SQLException {
        return buscarPorId(id, true);
    }

    private Cliente buscarPorId(int id, boolean bloquear) throws SQLException {
        String sql = SELECT + " WHERE id = ?" + (bloquear ? " FOR SHARE" : "");
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, dni = ?, telefono = ?, correo = ? WHERE id = ?";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getDni());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (PreparedStatement ps = ConexionBD.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Cliente leer(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("dni"),
                rs.getString("telefono"), rs.getString("correo"));
    }
}
