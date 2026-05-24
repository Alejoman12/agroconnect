package com.agroconnect.dao;

import com.agroconnect.model.*;
import com.agroconnect.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para las entidades Order y OrderItem.
 * El método createWithItems maneja una transacción completa:
 * inserta el pedido, los ítems y reduce el stock de los productos.
 */
public class OrderDAO {

    // ── Consultas ─────────────────────────────────────────────

    /** Devuelve todos los pedidos con sus ítems, orden descendente por fecha. */
    public List<Order> findAll() throws SQLException {
        final String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order order = mapOrder(rs);
                order.setItems(findItemsByOrderId(order.getId()));
                list.add(order);
            }
        }
        return list;
    }

    // ── Escritura transaccional ────────────────────────────────

    /**
     * Persiste un pedido completo en una única transacción:
     * 1. Inserta la cabecera del pedido en orders.
     * 2. Inserta cada ítem en order_items.
     * 3. Reduce el stock de cada producto en products.
     *
     * Si cualquier paso falla, se hace rollback completo.
     *
     * @throws SQLException si ocurre cualquier error de BD.
     */
    public void createWithItems(Order order, List<OrderItem> items)
            throws SQLException {

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Paso 1: insertar cabecera del pedido
            int orderId = insertOrderHeader(conn, order);

            // Paso 2: insertar ítems
            insertOrderItems(conn, orderId, items);

            // Paso 3: reducir stock (GREATEST previene stock negativo)
            reduceStock(conn, items);

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            DBConnection.close(conn);
        }
    }

    /** Actualiza el estado de entrega de un pedido. */
    public void updateDeliveryStatus(int orderId, String deliveryStatus)
            throws SQLException {
        final String sql =
            "UPDATE orders SET delivery_status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deliveryStatus);
            ps.setInt   (2, orderId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new SQLException("No se encontró pedido con id=" + orderId);
        }
    }

    // ── Métodos privados de transacción ───────────────────────

    private int insertOrderHeader(Connection conn, Order order)
            throws SQLException {
        final String sql =
            "INSERT INTO orders " +
            "(order_number, subtotal, tax, total, company_name, contact_name, " +
            " email, buyer_phone, status, delivery_status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending', 'pending')";

        try (PreparedStatement ps =
                 conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOrderNumber());
            ps.setDouble(2, order.getSubtotal());
            ps.setDouble(3, order.getTax());
            ps.setDouble(4, order.getTotal());
            ps.setString(5, order.getBuyerInfo().getCompanyName());
            ps.setString(6, order.getBuyerInfo().getContactName());
            ps.setString(7, order.getBuyerInfo().getEmail());
            ps.setString(8, order.getBuyerInfo().getPhone());
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) return generatedKeys.getInt(1);
                throw new SQLException("No se generó ID para el pedido.");
            }
        }
    }

    private void insertOrderItems(Connection conn, int orderId,
                                   List<OrderItem> items)
            throws SQLException {
        final String sql =
            "INSERT INTO order_items " +
            "(order_id, product_id, name, farmer, location, phone, " +
            " price, unit, quantity, image) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setInt   (1,  orderId);
                ps.setInt   (2,  item.getId());
                ps.setString(3,  item.getName());
                ps.setString(4,  item.getFarmer());
                ps.setString(5,  item.getLocation());
                ps.setString(6,  item.getPhone());
                ps.setDouble(7,  item.getPrice());
                ps.setString(8,  item.getUnit());
                ps.setDouble(9,  item.getQuantity());
                ps.setString(10, item.getImage());
                ps.executeUpdate();
            }
        }
    }

    private void reduceStock(Connection conn, List<OrderItem> items)
            throws SQLException {
        final String sql =
            "UPDATE products SET stock = GREATEST(0, stock - ?) WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setDouble(1, item.getQuantity());
                ps.setInt   (2, item.getId());
                ps.executeUpdate();
            }
        }
    }

    private List<OrderItem> findItemsByOrderId(int orderId) throws SQLException {
        final String sql =
            "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapItem(rs));
            }
        }
        return list;
    }

    // ── Mapeo ResultSet → entidades ───────────────────────────

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId            (rs.getInt      ("id"));
        o.setOrderNumber   (rs.getString   ("order_number"));
        o.setDate          (rs.getTimestamp("order_date"));
        o.setSubtotal      (rs.getDouble   ("subtotal"));
        o.setTax           (rs.getDouble   ("tax"));
        o.setTotal         (rs.getDouble   ("total"));
        o.setStatus        (rs.getString   ("status"));
        o.setDeliveryStatus(rs.getString   ("delivery_status"));

        BuyerInfo bi = new BuyerInfo();
        bi.setCompanyName(rs.getString("company_name"));
        bi.setContactName(rs.getString("contact_name"));
        bi.setEmail      (rs.getString("email"));
        bi.setPhone      (rs.getString("buyer_phone"));
        o.setBuyerInfo(bi);
        return o;
    }

    private OrderItem mapItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId      (rs.getInt    ("product_id"));
        item.setName    (rs.getString ("name"));
        item.setFarmer  (rs.getString ("farmer"));
        item.setLocation(rs.getString ("location"));
        item.setPhone   (rs.getString ("phone"));
        item.setPrice   (rs.getDouble ("price"));
        item.setUnit    (rs.getString ("unit"));
        item.setQuantity(rs.getDouble ("quantity"));
        item.setImage   (rs.getString ("image"));
        return item;
    }
}
