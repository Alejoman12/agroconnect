<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.CartItem, java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"distributor".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  @SuppressWarnings("unchecked")
  List<CartItem> cartItems = (List<CartItem>) session.getAttribute("cart");
  if (cartItems == null) cartItems = new ArrayList<>();

  double subtotal = 0;
  for (CartItem i : cartItems) subtotal += i.getPrice() * i.getQuantity();
  double tax   = Math.round(subtotal * 0.19);
  double total = subtotal + tax;

  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
%>

<div class="container">

  <div class="page-header"><h2>Carrito de Compras</h2></div>

  <% if (cartItems.isEmpty()) { %>
  <div class="empty-state" style="padding:80px 24px">
    <div class="empty-icon">🛒</div>
    <h3>Tu carrito está vacío</h3>
    <p>Explora el catálogo y agrega productos frescos de productores locales</p>
    <a href="<%= request.getContextPath() %>/products?view=catalog"
       class="btn btn-primary" style="margin-top:20px">
      Ver Catálogo
    </a>
  </div>

  <% } else { %>
  <div style="display:grid;grid-template-columns:1fr 340px;gap:28px;align-items:start">

    <%-- Lista de ítems --%>
    <div class="card">
      <% for (CartItem item : cartItems) { %>
      <div class="cart-item">
        <img src="<%= item.getImage() != null ? item.getImage() : "" %>"
             alt="<%= item.getName() %>" onerror="this.style.display='none'">
        <div class="cart-item-info">
          <div class="cart-item-name"><%= item.getName() %></div>
          <div class="cart-item-meta">Productor: <%= item.getFarmer() %></div>
          <div class="cart-item-meta">
            📍 <%= item.getLocation() != null ? item.getLocation() : "—" %>
          </div>
          <div class="cart-item-meta">
            📞 <%= item.getPhone() != null ? item.getPhone() : "—" %>
          </div>
          <div class="cart-item-price">
            $<%= nf.format(item.getPrice()) %> COP / <%= item.getUnit() %>
          </div>

          <div style="display:flex;align-items:center;
                      justify-content:space-between;flex-wrap:wrap;gap:10px">

            <%-- Control de cantidad --%>
            <div class="qty-control">
              <%-- Decrementar --%>
              <form action="<%= request.getContextPath() %>/cart"
                    method="post" style="display:inline">
                <input type="hidden" name="action"    value="update">
                <input type="hidden" name="productId" value="<%= item.getId() %>">
                <input type="hidden" name="quantity"  value="<%= (long)(item.getQuantity()-1) %>">
                <button type="submit" class="qty-btn"
                        <%= item.getQuantity() <= 1 ? "disabled" : "" %>>−</button>
              </form>

              <%-- Input directo --%>
              <form action="<%= request.getContextPath() %>/cart"
                    method="post" style="display:inline"
                    id="form-qty-<%= item.getId() %>">
                <input type="hidden" name="action"    value="update">
                <input type="hidden" name="productId" value="<%= item.getId() %>">
                <input type="number" name="quantity"
                       value="<%= (long) item.getQuantity() %>"
                       min="0" max="<%= (long) item.getStock() %>"
                       style="width:64px;text-align:center;padding:6px 8px;
                              border:1.5px solid var(--border);border-radius:8px;
                              background:var(--input-bg);font-family:inherit"
                       onchange="document.getElementById('form-qty-<%= item.getId() %>').submit()">
              </form>

              <%-- Incrementar --%>
              <form action="<%= request.getContextPath() %>/cart"
                    method="post" style="display:inline">
                <input type="hidden" name="action"    value="update">
                <input type="hidden" name="productId" value="<%= item.getId() %>">
                <input type="hidden" name="quantity"  value="<%= (long)(item.getQuantity()+1) %>">
                <button type="submit" class="qty-btn"
                        <%= item.getQuantity() >= item.getStock() ? "disabled" : "" %>>+</button>
              </form>

              <span class="text-muted text-xs"><%= item.getUnit() %></span>
            </div>

            <div style="display:flex;align-items:center;gap:12px">
              <strong style="font-size:1.05rem">
                $<%= nf.format((long)(item.getPrice() * item.getQuantity())) %> COP
              </strong>
              <%-- Eliminar ítem --%>
              <form action="<%= request.getContextPath() %>/cart"
                    method="post" style="display:inline">
                <input type="hidden" name="action"    value="remove">
                <input type="hidden" name="productId" value="<%= item.getId() %>">
                <button type="submit" class="btn btn-icon btn-ghost"
                        style="color:var(--destructive)">🗑️</button>
              </form>
            </div>
          </div>
        </div>
      </div>
      <% } %>
    </div>

    <%-- Columna derecha --%>
    <div>
      <%-- Información del comprador + checkout --%>
      <div class="card" style="margin-bottom:20px">
        <div class="card-body">
          <h3 style="margin-bottom:16px">Información del Comprador</h3>
          <%-- Este form es el checkout; el resumen tiene su propio submit button --%>
          <form action="<%= request.getContextPath() %>/orders"
                method="post" id="checkout-form">
            <input type="hidden" name="action" value="checkout">

            <div class="form-group" style="margin-bottom:12px">
              <label class="form-label">Centro de Distribución *</label>
              <input class="input" name="companyName"
                     placeholder="Ej. Distribuidora Orgánica del Valle" required>
            </div>
            <div class="form-group" style="margin-bottom:12px">
              <label class="form-label">Nombre de Contacto *</label>
              <input class="input" name="contactName"
                     placeholder="Nombre completo" required>
            </div>
            <div class="form-group" style="margin-bottom:12px">
              <label class="form-label">Email *</label>
              <input class="input" name="email" type="email"
                     placeholder="correo@ejemplo.com" required>
            </div>
            <div class="form-group">
              <label class="form-label">Teléfono</label>
              <input class="input" name="phone"
                     placeholder="+57 310 123 4567">
            </div>
          </form>
        </div>
      </div>

      <%-- Resumen del pedido --%>
      <div class="order-summary">
        <h3 style="margin-bottom:16px">Resumen del Pedido</h3>
        <div class="summary-row">
          <span>Subtotal:</span>
          <span>$<%= nf.format((long) subtotal) %> COP</span>
        </div>
        <div class="summary-row">
          <span>IVA (19%):</span>
          <span>$<%= nf.format((long) tax) %> COP</span>
        </div>
        <div class="summary-row summary-total">
          <span>Total:</span>
          <span>$<%= nf.format((long) total) %> COP</span>
        </div>
        <button type="submit" form="checkout-form"
                class="btn btn-primary btn-lg w-full" style="margin-top:16px">
          💳 Finalizar Pedido
        </button>
        <div class="alert alert-info" style="margin-top:12px;font-size:0.78rem">
          ℹ️ Los productos se reservarán por 24 horas
        </div>
      </div>
    </div>
  </div>
  <% } %>

</div>

<%@ include file="WEB-INF/footer.jsp" %>
