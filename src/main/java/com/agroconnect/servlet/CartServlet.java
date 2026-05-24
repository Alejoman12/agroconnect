package com.agroconnect.servlet;

import com.agroconnect.model.CartItem;
import com.agroconnect.model.Product;
import com.agroconnect.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del carrito de compras.
 * El carrito se almacena en la sesión HTTP como List&lt;CartItem&gt;.
 *
 * GET  /cart              → muestra cart.jsp
 * POST /cart action=add   → agrega o incrementa un producto
 * POST /cart action=update → cambia la cantidad de un ítem
 * POST /cart action=remove → elimina un ítem
 * POST /cart action=clear  → vacía el carrito
 */
@WebServlet("/cart")
public class CartServlet extends BaseServlet {

    private static final String SESSION_CART_KEY = "cart";

    // ── GET ──────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireRole(req, res, "distributor")) return;
        req.getRequestDispatcher("/cart.jsp").forward(req, res);
    }

    // ── POST ─────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!requireRole(req, res, "distributor")) return;
        req.setCharacterEncoding("UTF-8");

        String         action         = param(req, "action");
        int            productId      = paramInt(req, "productId", -1);
        List<CartItem> cart           = getOrCreateCart(req.getSession());
        ProductService productService = getProductService();

        try {
            switch (action) {

                case "add": {
                    if (productId <= 0) {
                        flashErr(req, "ID de producto inválido.");
                        res.sendRedirect(req.getContextPath() + "/products?view=catalog");
                        return;
                    }
                    Product product = productService.findById(productId);
                    if (product == null || !product.isAvailable()) {
                        flashErr(req, "Producto no disponible o sin stock.");
                        res.sendRedirect(req.getContextPath() + "/products?view=catalog");
                        return;
                    }
                    CartItem existing = findInCart(cart, productId);
                    if (existing != null) {
                        double newQty = existing.getQuantity() + 1;
                        if (newQty > product.getStock()) {
                            flashErr(req, "No hay suficiente stock disponible.");
                        } else {
                            existing.setQuantity(newQty);
                            flashOk(req, "Cantidad actualizada en el carrito.");
                        }
                    } else {
                        cart.add(new CartItem(product, 1));
                        flashOk(req, "«" + product.getName() + "» agregado al carrito.");
                    }
                    res.sendRedirect(req.getContextPath() + "/products?view=catalog");
                    return;
                }

                case "update": {
                    double qty = paramDouble(req, "quantity", 0);
                    CartItem item = findInCart(cart, productId);
                    if (item == null) {
                        res.sendRedirect(req.getContextPath() + "/cart");
                        return;
                    }
                    if (qty <= 0) {
                        cart.remove(item);
                        flashOk(req, "Producto eliminado del carrito.");
                    } else {
                        Product product = productService.findById(productId);
                        double maxStock = (product != null) ? product.getStock() : item.getStock();
                        if (qty > maxStock) {
                            flashErr(req, "Stock insuficiente. Disponible: " + (int) maxStock);
                        } else {
                            item.setQuantity(qty);
                        }
                    }
                    res.sendRedirect(req.getContextPath() + "/cart");
                    return;
                }

                case "remove": {
                    CartItem item = findInCart(cart, productId);
                    if (item != null) {
                        cart.remove(item);
                        flashOk(req, "Producto eliminado del carrito.");
                    }
                    res.sendRedirect(req.getContextPath() + "/cart");
                    return;
                }

                case "clear": {
                    cart.clear();
                    flashOk(req, "Carrito vaciado.");
                    res.sendRedirect(req.getContextPath() + "/products?view=catalog");
                    return;
                }

                default:
                    flashErr(req, "Acción no reconocida: " + action);
                    res.sendRedirect(req.getContextPath() + "/cart");
            }

        } catch (Exception e) {
            getServletContext().log("[CartServlet] Error: " + e.getMessage(), e);
            flashErr(req, "Error inesperado: " + e.getMessage());
            res.sendRedirect(req.getContextPath() + "/cart");
        }
    }

    // ── Métodos privados ──────────────────────────────────────

    /** Obtiene el carrito de la sesión, creándolo si no existe. */
    @SuppressWarnings("unchecked")
    private List<CartItem> getOrCreateCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    /** Busca un CartItem por ID de producto. Devuelve null si no está en el carrito. */
    private CartItem findInCart(List<CartItem> cart, int productId) {
        for (CartItem item : cart) {
            if (item.getId() == productId) return item;
        }
        return null;
    }
}
