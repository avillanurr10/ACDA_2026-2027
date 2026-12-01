package service;

import connection.ConexionBD;
import dao.ClienteDAO;
import dao.MotoDAO;
import dao.VentaDAO;
import model.Moto;
import model.Venta;
import model.VentaDetallada;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class VentaService {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final MotoDAO motoDAO = new MotoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public Venta registrarVenta(int idCliente, int idMoto, int cantidad) throws SQLException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        Connection conn = ConexionBD.getInstance();
        conn.setAutoCommit(false);
        Exception fallo = null;
        try {
            if (clienteDAO.buscarPorIdParaVenta(idCliente) == null) {
                throw new IllegalArgumentException("No existe un cliente con el ID " + idCliente + ".");
            }

            // Bloquea la fila hasta el commit para que el precio y el stock sean coherentes.
            Moto moto = motoDAO.buscarPorIdParaVenta(idMoto);
            if (moto == null) {
                throw new IllegalArgumentException("No existe una moto con el ID " + idMoto + ".");
            }
            if (moto.getStock() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente. Disponibles: " + moto.getStock() + ".");
            }

            BigDecimal total = moto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            Validaciones.importe(total, "El total de la venta");
            Venta venta = new Venta(LocalDate.now(), idCliente, idMoto, cantidad, total);
            if (!ventaDAO.insertar(venta) || !motoDAO.actualizarStock(idMoto, moto.getStock() - cantidad)) {
                throw new SQLException("No se pudo completar el registro de la venta.");
            }
            conn.commit();
            return venta;
        } catch (SQLException | RuntimeException e) {
            fallo = e;
            try {
                conn.rollback();
            } catch (SQLException errorRollback) {
                e.addSuppressed(errorRollback);
                try {
                    ConexionBD.cerrar();
                } catch (SQLException errorCierre) {
                    e.addSuppressed(errorCierre);
                }
                throw new SQLException("No se pudo confirmar la reversión de la venta. Revisa la conexión.", e);
            }
            if (e instanceof IllegalArgumentException) {
                throw new IllegalArgumentException("Venta cancelada (rollback). " + e.getMessage(), e);
            }
            throw new SQLException("Venta cancelada (rollback). " + e.getMessage(), e);
        } finally {
            try {
                if (!conn.isClosed()) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException errorAutoCommit) {
                if (fallo == null) {
                    throw new SQLException("La venta se guardó, pero no se pudo restaurar la conexión.", errorAutoCommit);
                }
                fallo.addSuppressed(errorAutoCommit);
            }
        }
    }

    public List<VentaDetallada> listarVentasDetalladas() throws SQLException {
        return ventaDAO.listarVentasDetalladas();
    }

    public List<VentaDetallada> listarVentasPorCliente(int idCliente) throws SQLException {
        if (clienteDAO.buscarPorId(idCliente) == null) {
            throw new IllegalArgumentException("No existe un cliente con el ID " + idCliente + ".");
        }
        return ventaDAO.listarVentasPorCliente(idCliente);
    }
}
