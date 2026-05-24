package com.agroconnect.dao;

import com.agroconnect.util.DBConnection;

import java.sql.*;

/**
 * Crea las tablas de la BD si no existen y siembra datos de demostración
 * solo si la tabla accounts está vacía.
 *
 * Separado de los DAOs para seguir el principio de responsabilidad única.
 */
public class SchemaInitializer {

    public void initialize() throws SQLException {
        createTables();
        if (isEmpty()) {
            seedDemoData();
        }
    }

    // ── DDL ───────────────────────────────────────────────────

    private void createTables() throws SQLException {
        String[] ddl = {
            // admin users table — separada de accounts para mayor seguridad
            "CREATE TABLE IF NOT EXISTS admin_users (" +
            "  id         INT AUTO_INCREMENT PRIMARY KEY," +
            "  username   VARCHAR(64)  NOT NULL," +
            "  password   VARCHAR(255) NOT NULL," +
            "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
            "  UNIQUE KEY uq_admin_username (username)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            "CREATE TABLE IF NOT EXISTS accounts (" +
            "  id         INT AUTO_INCREMENT PRIMARY KEY," +
            "  username   VARCHAR(64)  NOT NULL," +
            "  password   VARCHAR(255) NOT NULL," +
            "  type       VARCHAR(16)  NOT NULL," +
            "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
            "  active     TINYINT(1) NOT NULL DEFAULT 1," +
            "  location   VARCHAR(255)," +
            "  phone      VARCHAR(32)," +
            "  UNIQUE KEY uq_username (username)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            "CREATE TABLE IF NOT EXISTS products (" +
            "  id         INT AUTO_INCREMENT PRIMARY KEY," +
            "  name       VARCHAR(128)  NOT NULL," +
            "  farmer     VARCHAR(64)   NOT NULL," +
            "  price      DECIMAL(14,2) NOT NULL," +
            "  unit       VARCHAR(32)   NOT NULL DEFAULT 'kg'," +
            "  category   VARCHAR(64)," +
            "  image      VARCHAR(512)," +
            "  organic    TINYINT(1)   NOT NULL DEFAULT 0," +
            "  stock      DECIMAL(14,2) NOT NULL DEFAULT 0," +
            "  location   VARCHAR(255)," +
            "  phone      VARCHAR(32)," +
            "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
            "  INDEX idx_farmer   (farmer)," +
            "  INDEX idx_category (category)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            "CREATE TABLE IF NOT EXISTS orders (" +
            "  id              INT AUTO_INCREMENT PRIMARY KEY," +
            "  order_number    VARCHAR(32)   NOT NULL," +
            "  order_date      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP," +
            "  subtotal        DECIMAL(14,2) NOT NULL DEFAULT 0," +
            "  tax             DECIMAL(14,2) NOT NULL DEFAULT 0," +
            "  total           DECIMAL(14,2) NOT NULL DEFAULT 0," +
            "  company_name    VARCHAR(128)," +
            "  contact_name    VARCHAR(128)," +
            "  email           VARCHAR(128)," +
            "  buyer_phone     VARCHAR(32)," +
            "  status          VARCHAR(32)   NOT NULL DEFAULT 'pending'," +
            "  delivery_status VARCHAR(32)   NOT NULL DEFAULT 'pending'," +
            "  UNIQUE KEY uq_order_number (order_number)," +
            "  INDEX idx_status   (status)," +
            "  INDEX idx_delivery (delivery_status)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

            "CREATE TABLE IF NOT EXISTS order_items (" +
            "  id         INT AUTO_INCREMENT PRIMARY KEY," +
            "  order_id   INT           NOT NULL," +
            "  product_id INT           NOT NULL," +
            "  name       VARCHAR(128)," +
            "  farmer     VARCHAR(64)," +
            "  location   VARCHAR(255)," +
            "  phone      VARCHAR(32)," +
            "  price      DECIMAL(14,2)," +
            "  unit       VARCHAR(32)," +
            "  quantity   DECIMAL(14,2)," +
            "  image      VARCHAR(512)," +
            "  FOREIGN KEY fk_oi_order (order_id)" +
            "    REFERENCES orders(id) ON DELETE CASCADE," +
            "  INDEX idx_order_id  (order_id)," +
            "  INDEX idx_farmer_oi (farmer)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
        };

        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement()) {
            for (String sql : ddl) {
                stmt.execute(sql);
            }
        }
    }

    private boolean isEmpty() throws SQLException {
        final String sql = "SELECT COUNT(*) FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    // ── Datos de demostración ──────────────────────────────────

    private void seedDemoData() throws SQLException {
        seedAdmin();
        seedAccounts();
        seedProducts();
    }

    private void seedAdmin() throws SQLException {
        final String sql =
            "INSERT IGNORE INTO admin_users (username, password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123"); // TODO producción: hash BCrypt
            ps.executeUpdate();
        }
    }

    private void seedAccounts() throws SQLException {
        final String sql =
            "INSERT IGNORE INTO accounts " +
            "(username, password, type, active, location, phone) VALUES (?,?,?,1,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "demo_farmer");
            ps.setString(2, "1234");
            ps.setString(3, "farmer");
            ps.setString(4, "Vereda El Ejemplo, Zipaquirá");
            ps.setString(5, "+57 300 123 4567");
            ps.executeUpdate();

            ps.setString(1, "demo_distributor");
            ps.setString(2, "1234");
            ps.setString(3, "distributor");
            ps.setString(4, null);
            ps.setString(5, null);
            ps.executeUpdate();
        }
    }

    private void seedProducts() throws SQLException {
        final String sql =
            "INSERT IGNORE INTO products " +
            "(name, farmer, price, unit, category, image, organic, stock, location, phone) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?)";

        Object[][] data = {
            {"Tomates Cherry Orgánicos","demo_farmer",15000.0,"kg","Verduras",
             "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=400",1,50.0,
             "Vereda La Pradera, Cajicá","+57 310 234 5678"},
            {"Aguacates Hass","demo_farmer",8500.0,"kg","Frutas",
             "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=400",1,30.0,
             "Vereda El Hato, Subachoque","+57 315 876 5432"},
            {"Lechugas Hidropónicas","demo_farmer",3500.0,"unidad","Hortalizas",
             "https://images.unsplash.com/photo-1622206151226-18ca2c9ab4a1?w=400",0,100.0,
             "Vereda Cerca de Piedra, Chía","+57 320 456 7890"},
            {"Fresas Frescas","demo_farmer",12000.0,"kg","Frutas",
             "https://images.unsplash.com/photo-1518635017498-87f514b751ba?w=400",1,25.0,
             "Vereda San Antonio, Tenjo","+57 311 987 6543"},
            {"Zanahorias Orgánicas","demo_farmer",4500.0,"kg","Verduras",
             "https://images.unsplash.com/photo-1598170845058-32b9d6a5da37?w=400",1,60.0,
             "Vereda El Mortiño, Tabio","+57 318 234 5678"},
            {"Cilantro Fresco","demo_farmer",2000.0,"unidad","Hierbas Aromáticas",
             "https://images.unsplash.com/photo-1618375569909-3c8616cf7733?w=400",1,80.0,
             "Vereda Río Grande, Sopó","+57 312 654 3210"},
        };

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString (1, (String)  row[0]);
                ps.setString (2, (String)  row[1]);
                ps.setDouble (3, (Double)  row[2]);
                ps.setString (4, (String)  row[3]);
                ps.setString (5, (String)  row[4]);
                ps.setString (6, (String)  row[5]);
                ps.setInt    (7, (Integer) row[6]);
                ps.setDouble (8, (Double)  row[7]);
                ps.setString (9, (String)  row[8]);
                ps.setString (10,(String)  row[9]);
                ps.executeUpdate();
            }
        }
    }
}
