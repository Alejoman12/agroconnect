package com.agroconnect.servlet;

import com.agroconnect.model.*;
import com.agroconnect.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de pedidos.
 *
 * GET  /orders                         → historial del rol activo
 * POST /orders action=checkout         → distribuidor finaliza su compra
 * POST /orders action=updateDelivery   → campesino actualiza estado de entrega
 */
@WebServlet("/orders")
public class OrderServlet extends BaseServlet {

    private static final String SESSION_CART_KEY = "cart";

    // ── GET ──────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "farmer", "distributor")) return;

        User         user         = getUser(req);
        OrderService orderService = getOrderService();

        try {
            if (user.isFarmer()) {
                List<Order> farmerOrders =
                    orderService.getOrdersForFarmer(user.getUsername());
                req.setAttribute("farmerOrders", farmerOrders);
                req.getRequestDispatcher("/farmer-orders.jsp").forward(req, res);
            } else {
                List<Order> orders = orderService.getAllOrders();
                req.setAttribute("orders", orders);
                req.getRequestDispatcher("/order-history.jsp").forward(req, res);
            }

        } catch (Exception e) {
            getServletContext().log("[OrderServlet] Error GET: " + e.getMessage(), e);
            flashErr(req, "Error al cargar pedidos: " + e.getMessage());
            req.setAttribute("orders", new ArrayList<>());
            req.setAttribute("farmerOrders", new ArrayList<>());
            String fallback = user.isFarmer() ? "/farmer-orders.jsp" : "/order-history.jsp";
            req.getRequestDispatcher(fallback).forward(req, res);
        }
    }

    // ── POST ─────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "farmer", "distributor")) return;
        req.setCharacterEncoding("UTF-8");

        String       action       = param(req, "action");
        User         user         = getUser(req);
        OrderService orderService = getOrderService();

        try {
            switch (action) {

                case "checkout": {
                    if (!user.isDistributor()) {
                        res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
                        return;
                    }
                    handleCheckout(req, res, orderService);
                    return;
                }

                case "updateDelivery": {
                    if (!user.isFarmer()) {
                        res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
                        return;
                    }
                    int    orderId        = paramInt(req, "orderId", -1);
                    String deliveryStatus = param(req, "deliveryStatus");
                    orderService.updateDeliveryStatus(orderId, deliveryStatus);
                    flashOk(req, "Estado de entrega actualizado correctamente.");
                    res.sendRedirect(req.getContextPath() + "/orders");
                    return;
                }

                default:
                    flashErr(req, "Acción no reconocida: " + action);
                    res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
            }

        } catch (IllegalArgumentException e) {
            flashErr(req, e.getMessage());
            res.sendRedirect(req.getContextPath() + "/orders");
        } catch (Exception e) {
            getServletContext().log("[OrderServlet] Error POST action=" + action
                                   + ": " + e.getMessage(), e);
            flashErr(req, "Error en la base de datos: " + e.getMessage());
            res.sendRedirect(req.getContextPath() + "/orders");
        }
    }

    // ── Métodos privados ──────────────────────────────────────

    /**
     * Maneja el proceso de checkout:
     * 1. Obtiene el carrito y los datos del comprador.
     * 2. Delega el cálculo y persistencia a OrderService.
     * 3. Limpia el carrito de la sesión.
     */
    private void handleCheckout(HttpServletRequest req, HttpServletResponse res,
                                  OrderService orderService)
            throws Exception {

        // Construir BuyerInfo desde los parámetros del formulario
        BuyerInfo buyerInfo = new BuyerInfo(
            param(req, "companyName"),
            param(req, "contactName"),
            param(req, "email"),
            param(req, "phone")
        );

        // Obtener carrito de la sesión
        @SuppressWarnings("unchecked")
        List<CartItem> cart =
            (List<CartItem>) req.getSession().getAttribute(SESSION_CART_KEY);

        // Delegar toda la lógica al service
        String orderNumber = orderService.processCheckout(cart, buyerInfo);

        // Limpiar carrito de la sesión
        req.getSession().setAttribute(SESSION_CART_KEY, new ArrayList<>());

        flashOk(req, "¡Pedido #" + orderNumber + " realizado exitosamente!");
        res.sendRedirect(req.getContextPath() + "/orders");
    }
}
