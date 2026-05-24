package com.agroconnect.servlet;

import com.agroconnect.model.Account;
import com.agroconnect.service.AccountService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del panel de administración.
 *
 * GET  /admin  → carga cuentas vía AccountService y delega a admin.jsp
 * POST /admin  → create | toggle | delete → siempre redirige al GET
 *
 * La lógica de negocio (validaciones, reglas) está en AccountService.
 * Este servlet solo maneja flujo HTTP.
 */
@WebServlet("/admin")
public class AdminServlet extends BaseServlet {

    // ── GET ──────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "admin")) return;

        List<Account> accounts = new ArrayList<>();
        try {
            accounts = getAccountService().getAllAccounts();
        } catch (Exception e) {
            getServletContext().log("[AdminServlet] Error cargando cuentas: " + e.getMessage(), e);
            flashErr(req, "Error al cargar las cuentas: " + e.getMessage());
        }

        req.setAttribute("accounts", accounts);
        req.getRequestDispatcher("/admin.jsp").forward(req, res);
    }

    // ── POST ─────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "admin")) return;
        req.setCharacterEncoding("UTF-8");

        String         action         = param(req, "action");
        AccountService accountService = getAccountService();

        try {
            switch (action) {

                case "create": {
                    String username = param(req, "username");
                    String password = param(req, "password");
                    String type     = param(req, "type");
                    String location = param(req, "location");
                    String phone    = param(req, "phone");

                    // Toda la lógica de validación está en AccountService
                    accountService.createAccount(username, password, type, location, phone);
                    flashOk(req, "Cuenta «" + username + "» creada exitosamente.");
                    break;
                }

                case "toggle": {
                    int id = paramInt(req, "accountId", -1);
                    accountService.toggleActive(id);
                    flashOk(req, "Estado de cuenta actualizado.");
                    break;
                }

                case "delete": {
                    int id = paramInt(req, "accountId", -1);
                    accountService.deleteAccount(id);
                    flashOk(req, "Cuenta eliminada correctamente.");
                    break;
                }

                default:
                    flashErr(req, "Acción no reconocida: " + action);
            }

        } catch (IllegalArgumentException e) {
            // Errores de validación de negocio (mensaje amigable al usuario)
            flashErr(req, e.getMessage());
        } catch (Exception e) {
            getServletContext().log("[AdminServlet] Error en acción '" + action + "': "
                                   + e.getMessage(), e);
            flashErr(req, "Error en la base de datos: " + e.getMessage());
        }

        // Siempre redirige al GET para recargar desde MySQL
        res.sendRedirect(req.getContextPath() + "/admin");
    }
}
