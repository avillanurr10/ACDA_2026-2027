package service;

import dao.ClienteDAO;
import model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteService {
    private final ClienteDAO dao = new ClienteDAO();

    public void alta(Cliente cliente) throws SQLException {
        validar(cliente);
        try {
            dao.insertar(cliente);
        } catch (SQLException e) {
            gestionarDniDuplicado(e);
        }
    }

    public List<Cliente> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Cliente buscarPorId(int id) throws SQLException {
        Cliente cliente = dao.buscarPorId(id);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un cliente con el ID " + id + ".");
        }
        return cliente;
    }

    public void actualizar(Cliente cliente) throws SQLException {
        validar(cliente);
        try {
            if (!dao.actualizar(cliente)) {
                throw new IllegalArgumentException("No existe un cliente con el ID " + cliente.getId() + ".");
            }
        } catch (SQLException e) {
            gestionarDniDuplicado(e);
        }
    }

    public void baja(int id) throws SQLException {
        try {
            if (!dao.eliminar(id)) {
                throw new IllegalArgumentException("No existe un cliente con el ID " + id + ".");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalArgumentException("El cliente tiene ventas asociadas y no se puede dar de baja.", e);
            }
            throw e;
        }
    }

    private void validar(Cliente cliente) {
        Validaciones.textoObligatorio(cliente.getNombre(), "El nombre", 100);
        Validaciones.textoObligatorio(cliente.getDni(), "El DNI", 15);
        Validaciones.textoObligatorio(cliente.getCorreo(), "El correo", 120);
        String correo = cliente.getCorreo();
        if (!correo.matches("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+")) {
            throw new IllegalArgumentException("Introduce un correo válido con @ y un punto en el dominio.");
        }
        if (cliente.getTelefono() != null && cliente.getTelefono().length() > 20) {
            throw new IllegalArgumentException("El teléfono admite hasta 20 caracteres.");
        }
    }

    private void gestionarDniDuplicado(SQLException e) throws SQLException {
        if (e.getErrorCode() == 1062) {
            throw new IllegalArgumentException("Ya existe un cliente con ese DNI.", e);
        }
        throw e;
    }
}
