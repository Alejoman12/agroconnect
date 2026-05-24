package com.agroconnect.servlet;

import com.agroconnect.dao.AccountDAO;
import com.agroconnect.model.Account;
import com.agroconnect.model.User;
import com.agroconnect.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

/**
 * Controlador de autenticación.
 *
 * GET  /login  → redirige a login.jsp (o al dashboard si ya hay sesión)
 * POST /login  → valida credenciales contra MySQL y crea sesión
 *
 * MEJORA: el admin ya NO tiene credenciales hardcodeadas.
 * Se autentica contra la tabla admin_users de MySQL.
 * Credencial inicial: admin / admin123 (sembrada por SchemaInitializer).
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    // ── GET ──────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (getUser(req) != null) {
            // Ya autenticado → ir al panel correspondiente
            res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    // ── POST ─────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String username = param(req, "username");
        String password = param(req, "password");
        String userType = param(req, "userType");  // farmer | distributor | admin

        // Validación básica de campos requeridos
        if (username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "El usuario y la contraseña son obligatorios.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }

        try {
            if ("admin".equals(userType)) {
                authenticateAdmin(req, res, username, password);
            } else {
                authenticateUser(req, res, username, password, userType);
            }
        } catch (SQLException e) {
            getServletContext().log("[LoginServlet] Error de BD: " + e.getMessage(), e);
            req.setAttribute("error",
                "Error al conectar con la base de datos. Contacta al administrador.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
        }
    }

    // ── Métodos privados ──────────────────────────────────────

    /**
     * Autentica al administrador contra la tabla admin_users de MySQL.
     * Ya NO hay credenciales hardcodeadas en el código fuente.
     */
    private void authenticateAdmin(HttpServletRequest req, HttpServletResponse res,
                                    String username, String password)
            throws IOException, ServletException, SQLException {

        final String sql =
            "SELECT id FROM admin_users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    createSession(req, username, User.ROLE_ADMIN);
                    res.sendRedirect(req.getContextPath() + "/admin");
                } else {
                    req.setAttribute("error", "Credenciales de administrador incorrectas.");
                    req.getRequestDispatcher("/login.jsp").forward(req, res);
                }
            }
        }
    }

    /**
     * Autentica a un campesino o distribuidor contra la tabla accounts.
     */
    private void authenticateUser(HttpServletRequest req, HttpServletResponse res,
                                   String username, String password, String userType)
            throws IOException, ServletException, SQLException {

        AccountDAO accountDAO = (AccountDAO) getServletContext().getAttribute("accountDAO");
        Account account = accountDAO.findByCredentials(username, password, userType);

        if (account == null) {
            req.setAttribute("error",
                "Usuario o contraseña incorrectos, o la cuenta está inactiva.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }

        createSession(req, username, userType);

        if (User.ROLE_FARMER.equals(userType)) {
            res.sendRedirect(req.getContextPath() + "/products?view=pos");
        } else {
            res.sendRedirect(req.getContextPath() + "/products?view=catalog");
        }
    }

    /**
     * Invalida la sesión existente y crea una nueva con el usuario autenticado.
     */
    private void createSession(HttpServletRequest req, String username, String type) {
        // Invalidar sesión previa para prevenir session fixation
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) oldSession.invalidate();

        HttpSession newSession = req.getSession(true);
        newSession.setAttribute("user", new User(username, type));
        newSession.setMaxInactiveInterval(30 * 60); // 30 minutos
    }
}
