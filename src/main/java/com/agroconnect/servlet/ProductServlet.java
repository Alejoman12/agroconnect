package com.agroconnect.servlet;

import com.agroconnect.model.Account;
import com.agroconnect.model.Product;
import com.agroconnect.model.User;
import com.agroconnect.service.AccountService;
import com.agroconnect.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de productos.
 *
 * GET  /products?view=pos      → farmer-pos.jsp   (inventario del campesino)
 * GET  /products?view=publish  → farmer-publish.jsp
 * GET  /products?view=catalog  → catalog.jsp       (catálogo para distribuidores)
 *
 * POST /products action=create    → publica nuevo producto
 * POST /products action=update    → actualiza producto existente
 * POST /products action=addStock  → incrementa stock
 * POST /products action=delete    → elimina producto
 */
@WebServlet("/products")
public class ProductServlet extends BaseServlet {

    // ── GET ──────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "farmer", "distributor")) return;

        User           user           = getUser(req);
        String         view           = param(req, "view");
        ProductService productService = getProductService();
        AccountService accountService = getAccountService();

        try {
            if (user.isFarmer()) {
                List<Product> products = productService.getProductsByFarmer(user.getUsername());

                if ("publish".equals(view)) {
                    Account farmerAccount = accountService.findByUsername(user.getUsername());
                    req.setAttribute("farmerProducts", products);
                    req.setAttribute("farmerAccount",  farmerAccount);
                    req.getRequestDispatcher("/farmer-publish.jsp").forward(req, res);
                } else {
                    // view=pos (default para campesinos)
                    req.setAttribute("products", products);
                    req.getRequestDispatcher("/farmer-pos.jsp").forward(req, res);
                }

            } else {
                // Distribuidor → catálogo completo
                List<Product> products = productService.getAllProducts();
                req.setAttribute("products", products);
                req.getRequestDispatcher("/catalog.jsp").forward(req, res);
            }

        } catch (Exception e) {
            getServletContext().log("[ProductServlet] Error GET: " + e.getMessage(), e);
            flashErr(req, "Error al cargar productos: " + e.getMessage());
            req.setAttribute("products", new ArrayList<>());
            String fallback = user.isFarmer() ? "/farmer-pos.jsp" : "/catalog.jsp";
            req.getRequestDispatcher(fallback).forward(req, res);
        }
    }

    // ── POST ─────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "farmer")) return;
        req.setCharacterEncoding("UTF-8");

        String         action         = param(req, "action");
        User           user           = getUser(req);
        ProductService productService = getProductService();

        try {
            switch (action) {

                case "create": {
                    productService.publishProduct(
                        user.getUsername(),
                        param(req, "name"),
                        paramDouble(req, "price", 0),
                        paramDouble(req, "stock", 0),
                        param(req, "category"),
                        param(req, "unit"),
                        param(req, "image"),
                        paramBoolean(req, "organic")
                    );
                    flashOk(req, "Producto «" + param(req, "name") + "» publicado exitosamente.");
                    res.sendRedirect(req.getContextPath() + "/products?view=publish");
                    return;
                }

                case "update": {
                    productService.updateProduct(
                        paramInt(req, "productId", -1),
                        param(req, "name"),
                        paramDouble(req, "price", 0),
                        paramDouble(req, "stock", 0),
                        param(req, "category"),
                        param(req, "unit"),
                        param(req, "image"),
                        param(req, "location"),
                        param(req, "phone"),
                        paramBoolean(req, "organic")
                    );
                    flashOk(req, "Producto actualizado exitosamente.");
                    res.sendRedirect(req.getContextPath() + "/products?view=pos");
                    return;
                }

                case "addStock": {
                    int    productId = paramInt   (req, "productId", -1);
                    double amount    = paramDouble (req, "amount", 10);
                    productService.addStock(productId, amount);
                    flashOk(req, "Stock actualizado: +" + (int) amount + " unidades.");
                    res.sendRedirect(req.getContextPath() + "/products?view=pos");
                    return;
                }

                case "delete": {
                    int productId = paramInt(req, "productId", -1);
                    productService.deleteProduct(productId);
                    flashOk(req, "Producto eliminado correctamente.");
                    res.sendRedirect(req.getContextPath() + "/products?view=pos");
                    return;
                }

                default:
                    flashErr(req, "Acción no reconocida: " + action);
                    res.sendRedirect(req.getContextPath() + "/products?view=pos");
            }

        } catch (IllegalArgumentException e) {
            flashErr(req, e.getMessage());
            String redirect = "create".equals(action)
                ? "/products?view=publish"
                : "/products?view=pos";
            res.sendRedirect(req.getContextPath() + redirect);

        } catch (Exception e) {
            getServletContext().log("[ProductServlet] Error POST action=" + action
                                   + ": " + e.getMessage(), e);
            flashErr(req, "Error en la base de datos: " + e.getMessage());
            res.sendRedirect(req.getContextPath() + "/products?view=pos");
        }
    }
}
