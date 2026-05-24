package com.agroconnect.dao;

import com.agroconnect.model.Product;
import com.agroconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Product.
 * Cada método gestiona su propia conexión JDBC.
 */
public class ProductDAO {

    // ── Consultas ─────────────────────────────────────────────

    /** Devuelve todos los productos del catálogo ordenados por ID. */
    public List<Product> findAll() throws SQLException {
        final String sql = "SELECT * FROM products ORDER BY id ASC";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Devuelve los productos de un campesino específico. */
    public List<Product> findByFarmer(String farmerUsername) throws SQLException {
        final String sql =
            "SELECT * FROM products WHERE farmer = ? ORDER BY id ASC";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, farmerUsername);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Busca un producto por su ID. Devuelve null si no existe. */
    public Product findById(int id) throws SQLException {
        final String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── Escritura ─────────────────────────────────────────────

    /** Inserta un nuevo producto en la BD. */
    public void create(Product p) throws SQLException {
        final String sql =
            "INSERT INTO products " +
            "(name, farmer, price, unit, category, image, organic, stock, location, phone) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString (1,  p.getName());
            ps.setString (2,  p.getFarmer());
            ps.setDouble (3,  p.getPrice());
            ps.setString (4,  p.getUnit());
            ps.setString (5,  p.getCategory());
            ps.setString (6,  p.getImage());
            ps.setBoolean(7,  p.isOrganic());
            ps.setDouble (8,  p.getStock());
            ps.setString (9,  p.getLocation());
            ps.setString (10, p.getPhone());
            ps.executeUpdate();
        }
    }

    /** Actualiza nombre, precio, stock y demás campos de un producto existente. */
    public void update(Product p) throws SQLException {
        final String sql =
            "UPDATE products " +
            "SET name = ?, price = ?, unit = ?, category = ?, image = ?, " +
            "    organic = ?, stock = ?, location = ?, phone = ? " +
            "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString (1,  p.getName());
            ps.setDouble (2,  p.getPrice());
            ps.setString (3,  p.getUnit());
            ps.setString (4,  p.getCategory());
            ps.setString (5,  p.getImage());
            ps.setBoolean(6,  p.isOrganic());
            ps.setDouble (7,  p.getStock());
            ps.setString (8,  p.getLocation());
            ps.setString (9,  p.getPhone());
            ps.setInt    (10, p.getId());
            ps.executeUpdate();
        }
    }

    /** Incrementa el stock de un producto en la cantidad indicada. */
    public void addStock(int id, double amount) throws SQLException {
        final String sql =
            "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt   (2, id);
            ps.executeUpdate();
        }
    }

    /** Elimina un producto de la BD. */
    public void delete(int id) throws SQLException {
        final String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── Mapeo ResultSet → Product ──────────────────────────────

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId      (rs.getInt    ("id"));
        p.setName    (rs.getString ("name"));
        p.setFarmer  (rs.getString ("farmer"));
        p.setPrice   (rs.getDouble ("price"));
        p.setUnit    (rs.getString ("unit"));
        p.setCategory(rs.getString ("category"));
        p.setImage   (rs.getString ("image"));
        p.setOrganic (rs.getBoolean("organic"));
        p.setStock   (rs.getDouble ("stock"));
        p.setLocation(rs.getString ("location"));
        p.setPhone   (rs.getString ("phone"));
        return p;
    }
}
