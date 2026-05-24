package com.agroconnect.dao;

import com.agroconnect.model.Account;
import com.agroconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Account.
 * Cada método gestiona su propia conexión JDBC.
 */
public class AccountDAO {

    // ── Autenticación ─────────────────────────────────────────

    /**
     * Busca una cuenta activa por username, password y tipo.
     * @return Account si las credenciales son válidas, null si no.
     */
    public Account findByCredentials(String username, String password, String type)
            throws SQLException {
        final String sql =
            "SELECT * FROM accounts " +
            "WHERE username = ? AND password = ? AND type = ? AND active = 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── Consultas ─────────────────────────────────────────────

    /** Devuelve todas las cuentas ordenadas por fecha de creación desc. */
    public List<Account> findAll() throws SQLException {
        final String sql = "SELECT * FROM accounts ORDER BY created_at DESC";
        List<Account> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Busca una cuenta por nombre de usuario (cualquier tipo). */
    public Account findByUsername(String username) throws SQLException {
        final String sql = "SELECT * FROM accounts WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── Escritura ─────────────────────────────────────────────

    /**
     * Inserta una nueva cuenta.
     * @throws SQLException si el username ya existe (UNIQUE constraint).
     */
    public void create(Account account) throws SQLException {
        final String sql =
            "INSERT INTO accounts (username, password, type, active, location, phone) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString (1, account.getUsername());
            ps.setString (2, account.getPassword());
            ps.setString (3, account.getType());
            ps.setBoolean(4, account.isActive());
            ps.setString (5, account.getLocation());
            ps.setString (6, account.getPhone());
            ps.executeUpdate();
        }
    }

    /**
     * Invierte el estado active (1→0 o 0→1) de la cuenta indicada.
     * @throws SQLException si la cuenta no existe.
     */
    public void toggleActive(int id) throws SQLException {
        final String sql =
            "UPDATE accounts SET active = IF(active = 1, 0, 1) WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new SQLException("No se encontró cuenta con id=" + id);
        }
    }

    /**
     * Elimina permanentemente una cuenta de la BD.
     * @throws SQLException si la cuenta no existe.
     */
    public void delete(int id) throws SQLException {
        final String sql = "DELETE FROM accounts WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new SQLException("No se encontró cuenta con id=" + id);
        }
    }

    // ── Mapeo ResultSet → Account ──────────────────────────────

    private Account mapRow(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setId       (rs.getInt      ("id"));
        a.setUsername (rs.getString   ("username"));
        a.setPassword (rs.getString   ("password"));
        a.setType     (rs.getString   ("type"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        a.setActive   (rs.getBoolean  ("active"));
        a.setLocation (rs.getString   ("location"));
        a.setPhone    (rs.getString   ("phone"));
        return a;
    }
}
