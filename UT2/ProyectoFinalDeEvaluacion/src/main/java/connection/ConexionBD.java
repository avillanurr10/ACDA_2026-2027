package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static Connection conexion;

    private ConexionBD() {
    }

    public static synchronized Connection getInstance() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(
                    System.getenv().getOrDefault("ACDA_DB_URL", "jdbc:mysql://localhost:3306/acda_ut2"),
                    System.getenv().getOrDefault("ACDA_DB_USER", "root"),
                    System.getenv().getOrDefault("ACDA_DB_PASSWORD", "root"));
        }
        return conexion;
    }

    public static synchronized void cerrar() throws SQLException {
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
    }
}
