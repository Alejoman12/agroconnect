package com.agroconnect.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexiones JDBC.
 * Carga el driver MySQL una sola vez y expone getConnection().
 *
 * En producción reemplaza esto por un DataSource con pool (HikariCP, DBCP2…).
 */
public class DBConnection {

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "MySQL JDBC driver no encontrado. "
              + "Agrega mysql-connector-j-*.jar a WEB-INF/lib/. Error: " + e.getMessage());
        }
    }

    /** Devuelve una conexión nueva a MySQL usando ConnectionConfig. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            ConnectionConfig.URL,
            ConnectionConfig.USER,
            ConnectionConfig.PASSWORD
        );
    }

    /** Cierra una conexión sin lanzar excepción (útil en finally). */
    public static void close(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    private DBConnection() {}  // utilidad — no instanciar
}
