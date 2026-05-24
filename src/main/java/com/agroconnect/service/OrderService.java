package com.agroconnect.service;

import com.agroconnect.dao.OrderDAO;
import com.agroconnect.model.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de negocio para la gestión de pedidos.
 * Centraliza el cálculo de totales, IVA y construcción del pedido.
 */
public class OrderService {

    /** Tasa de IVA aplicable en Colombia. */
    private static final double IVA_RATE = 0.19;

    private final OrderDAO orderDAO;

    public OrderService(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
    }

    /** Devuelve todos los pedidos ordenados por fecha descendente. */
    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.findAll();
    }

    /**
     * Devuelve solo los pedidos que contienen al menos un producto
     * del campesino indicado.
     */
    public List<Order> getOrdersForFarmer(String farmerUsername) throws SQLException {
        List<Order> all    = orderDAO.findAll();
        List<Order> result = new ArrayList<>();
        for (Order order : all) {
            boolean hasFarmerItems = order.getItems().stream()
                .anyMatch(item -> farmerUsername.equals(item.getFarmer()));
            if (hasFarmerItems) result.add(order);
        }
        return result;
    }

    /**
     * Procesa el checkout: crea el pedido, guarda en BD y reduce el stock.
     * Todo en una misma transacción de BD.
     *
     * @param cart       ítems del carrito de la sesión
     * @param buyerInfo  datos del comprador
     * @return           el número de pedido generado
     * @throws IllegalArgumentException si el carrito está vacío o los datos son inválidos
     * @throws SQLException             si ocurre error de BD
     */
    public String processCheckout(List<CartItem> cart, BuyerInfo buyerInfo)
            throws IllegalArgumentException, SQLException {

        // Validaciones de negocio
        if (cart == null || cart.isEmpty())
            throw new IllegalArgumentException("El carrito está vacío.");
        if (buyerInfo == null
                || isBlank(buyerInfo.getCompanyName())
                || isBlank(buyerInfo.getContactName())
                || isBlank(buyerInfo.getEmail()))
            throw new IllegalArgumentException(
                "Empresa, nombre de contacto y email son obligatorios.");

        // Calcular totales
        double subtotal = cart.stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
        double tax   = Math.round(subtotal * IVA_RATE);
        double total = subtotal + tax;

        // Construir número único de pedido
        String orderNumber = "ORD-" + (System.currentTimeMillis() % 1_000_000L);

        // Construir objeto Order
        Order order = new Order();
        order.setOrderNumber   (orderNumber);
        order.setDate          (new java.util.Date());
        order.setSubtotal      (subtotal);
        order.setTax           (tax);
        order.setTotal         (total);
        order.setStatus        ("pending");
        order.setDeliveryStatus("pending");
        order.setBuyerInfo     (buyerInfo);

        // Convertir CartItems a OrderItems
        List<OrderItem> items = new ArrayList<>();
        for (CartItem ci : cart) {
            items.add(new OrderItem(ci));
        }
        order.setItems(items);

        // Persiste en BD (transacción: pedido + ítems + reduce stock)
        orderDAO.createWithItems(order, items);

        return orderNumber;
    }

    /**
     * Actualiza el estado de entrega de un pedido.
     *
     * @throws IllegalArgumentException si el estado es inválido
     */
    public void updateDeliveryStatus(int orderId, String deliveryStatus)
            throws IllegalArgumentException, SQLException {

        if (orderId <= 0)
            throw new IllegalArgumentException("ID de pedido inválido.");

        // Estados válidos
        switch (deliveryStatus) {
            case "pending":
            case "preparing":
            case "in_transit":
            case "delivered":
                break;
            default:
                throw new IllegalArgumentException(
                    "Estado de entrega inválido: " + deliveryStatus);
        }

        orderDAO.updateDeliveryStatus(orderId, deliveryStatus);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
