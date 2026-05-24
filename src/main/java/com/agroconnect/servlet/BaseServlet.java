package com.agroconnect.servlet;

import com.agroconnect.model.User;
import com.agroconnect.service.AccountService;
import com.agroconnect.service.OrderService;
import com.agroconnect.service.ProductService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet base compartido por todos los controladores.
 *
 * Responsabilidades:
 *  - Acceso a los Services (no a los DAOs directamente)
 *  - Gestión de sesión (getUser, requireRole)
 *  - Mensajes flash (flashOk, flashErr, flashWarn)
 *  - Parseo de parámetros (param, paramInt, paramDouble)
 */
public abstract class BaseServlet extends HttpServlet {

    // ── Acceso a servicios ────────────────────────────────────

    protected AccountService getAccountService() {
        return (AccountService) getServletContext().getAttribute("accountService");
    }

    protected ProductService getProductService() {
        return (ProductService) getServletContext().getAttribute("productService");
    }

    protected OrderService getOrderService() {
        return (OrderService) getServletContext().getAttribute("orderService");
    }

    // ── Sesión ────────────────────────────────────────────────

    /** Devuelve el usuario autenticado o null si no hay sesión. */
    protected User getUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    /**
     * Verifica autenticación y que el usuario tenga al menos uno de los roles.
     * Si no cumple, redirige y devuelve false para que el servlet retorne.
     */
    protected boolean requireRole(HttpServletRequest req,
                                   HttpServletResponse res,
                                   String... roles) throws IOException {
        User user = getUser(req);
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return false;
        }
        for (String role : roles) {
            if (role.equals(user.getType())) return true;
        }
        res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
        return false;
    }

    // ── Mensajes flash ────────────────────────────────────────

    /** Almacena un mensaje flash en sesión. Lo consume footer.jsp. */
    protected void flash(HttpServletRequest req, String message, String type) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashMsg",  message);
        session.setAttribute("flashType", type);
    }

    protected void flashOk  (HttpServletRequest req, String msg) { flash(req, msg, "success"); }
    protected void flashErr (HttpServletRequest req, String msg) { flash(req, msg, "error");   }
    protected void flashWarn(HttpServletRequest req, String msg) { flash(req, msg, "warning"); }

    // ── Parseo de parámetros ──────────────────────────────────

    /** Devuelve el parámetro de la request como String trimado, nunca null. */
    protected String param(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return (value != null) ? value.trim() : "";
    }

    /** Parsea el parámetro como int. Devuelve defaultValue si no se puede parsear. */
    protected int paramInt(HttpServletRequest req, String name, int defaultValue) {
        try {
            return Integer.parseInt(req.getParameter(name));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /** Parsea el parámetro como double. Devuelve defaultValue si no se puede parsear. */
    protected double paramDouble(HttpServletRequest req, String name, double defaultValue) {
        try {
            return Double.parseDouble(req.getParameter(name));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Parsea un checkbox HTML: devuelve true si el parámetro es "true", "on" o "yes".
     * Los checkboxes HTML envían "on" cuando están marcados.
     */
    protected boolean paramBoolean(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return "true".equalsIgnoreCase(value)
            || "on".equalsIgnoreCase(value)
            || "yes".equalsIgnoreCase(value);
    }
}
