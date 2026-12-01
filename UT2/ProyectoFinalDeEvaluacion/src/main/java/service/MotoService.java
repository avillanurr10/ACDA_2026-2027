package service;

import dao.MotoDAO;
import model.Moto;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class MotoService {
    private final MotoDAO dao = new MotoDAO();

    public void alta(Moto moto) throws SQLException {
        Validaciones.textoObligatorio(moto.getMarca(), "La marca", 50);
        Validaciones.textoObligatorio(moto.getModelo(), "El modelo", 80);
        if (moto.getCilindrada() <= 0) {
            throw new IllegalArgumentException("La cilindrada debe ser mayor que cero.");
        }
        validarPrecioYStock(moto.getPrecio(), moto.getStock());
        dao.insertar(moto);
    }

    public List<Moto> listarTodas() throws SQLException {
        return dao.listarTodas();
    }

    public Moto buscarPorId(int id) throws SQLException {
        Moto moto = dao.buscarPorId(id);
        if (moto == null) {
            throw new IllegalArgumentException("No existe una moto con el ID " + id + ".");
        }
        return moto;
    }

    public void actualizarPrecioYStock(int id, BigDecimal precio, int stock) throws SQLException {
        validarPrecioYStock(precio, stock);
        if (!dao.actualizarPrecioYStock(id, precio, stock)) {
            throw new IllegalArgumentException("No existe una moto con el ID " + id + ".");
        }
    }

    public void baja(int id) throws SQLException {
        try {
            if (!dao.eliminar(id)) {
                throw new IllegalArgumentException("No existe una moto con el ID " + id + ".");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalArgumentException("La moto tiene ventas asociadas y no se puede dar de baja.", e);
            }
            throw e;
        }
    }

    private void validarPrecioYStock(BigDecimal precio, int stock) {
        Validaciones.importe(precio, "El precio");
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
    }
}
