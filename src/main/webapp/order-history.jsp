<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Order, com.agroconnect.model.OrderItem,
                 java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"distributor".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  List<Order> orders = (List<Order>) request.getAttribute("orders");
  if (orders == null) orders = new ArrayList<>();

  double totalSpent = 0;
  long completed = 0, pending = 0;
  for (Order o : orders) {
    totalSpent += o.getTotal();
    if ("completed".equals(o.getStatus()))  completed++;
    if ("pending".equals(o.getStatus()))    pending++;
  }

  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
  java.text.SimpleDateFormat sdf =
      new java.text.SimpleDateFormat("d 'de' MMMM yyyy, HH:mm",
                                     new java.util.Locale("es","CO"));

  java.util.Map<String,String> osLabel = new java.util.LinkedHashMap<>();
  osLabel.put("pending",    "Pendiente");
  osLabel.put("processing", "En Proceso");
  osLabel.put("completed",  "Completado");
  osLabel.put("cancelled",  "Cancelado");

  java.util.Map<String,String> osChip = new java.util.HashMap<>();
  osChip.put("pending",    "chip-orange");
  osChip.put("processing", "chip-blue");
  osChip.put("completed",  "chip-green");
  osChip.put("cancelled",  "chip-red");

  java.util.Map<String,String> dsLabel = new java.util.LinkedHashMap<>();
  dsLabel.put("pending",    "Recibido");
  dsLabel.put("preparing",  "Preparando");
  dsLabel.put("in_transit", "En Camino");
  dsLabel.put("delivered",  "Entregado");

  java.util.Map<String,String> dsChip = new java.util.HashMap<>();
  dsChip.put("pending",    "chip-gray");
  dsChip.put("preparing",  "chip-blue");
  dsChip.put("in_transit", "chip-orange");
  dsChip.put("delivered",  "chip-green");
%>

<div class="container">

  <div class="page-header">
    <h2>Historial de Pedidos — <%= _user.getUsername() %></h2>
  </div>

  <%-- Stats --%>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div>
        <div class="stat-label">Total Pedidos</div>
        <div class="stat-value"><%= orders.size() %></div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">📦</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Total Gastado</div>
        <div class="stat-value" style="font-size:1.2rem">
          $<%= nf.format((long) totalSpent) %>
        </div>
      </div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">💰</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Completados</div>
        <div class="stat-value" style="color:var(--primary-light)">
          <%= completed %>
        </div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">✅</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Pendientes</div>
        <div class="stat-value" style="color:var(--warning)"><%= pending %></div>
      </div>
      <div class="stat-icon" style="background:#ffedd5;color:#c2410c">⏳</div>
    </div>
  </div>

  <% if (orders.isEmpty()) { %>
  <div class="card">
    <div class="empty-state">
      <div class="empty-icon">📋</div>
      <h3>No hay pedidos registrados</h3>
      <p>Realiza tu primera compra y aparecerá aquí</p>
    </div>
  </div>

  <% } else {
       for (Order order : orders) {
         String os = order.getStatus()         != null ? order.getStatus()         : "pending";
         String ds = order.getDeliveryStatus() != null ? order.getDeliveryStatus() : "pending";
  %>
  <div class="accordion" id="oh-<%= order.getId() %>">
    <div class="accordion-header"
         onclick="this.closest('.accordion').classList.toggle('open')">

      <div style="display:flex;align-items:center;gap:20px;flex:1;flex-wrap:wrap">
        <div>
          <div class="font-semibold">Pedido #<%= order.getOrderNumber() %></div>
          <div class="text-muted text-xs">
            <%= order.getDate() != null ? sdf.format(order.getDate()) : "—" %>
          </div>
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap">
          <span class="chip <%= osChip.getOrDefault(os,"chip-gray") %>">
            <%= osLabel.getOrDefault(os, os) %>
          </span>
          <span class="chip <%= dsChip.getOrDefault(ds,"chip-gray") %>">
            <%= dsLabel.getOrDefault(ds, ds) %>
          </span>
        </div>
      </div>

      <div style="text-align:right;margin-right:8px;white-space:nowrap">
        <div class="text-xs text-muted">Total</div>
        <div class="font-semibold text-primary">
          $<%= nf.format((long) order.getTotal()) %> COP
        </div>
      </div>
      <span class="accordion-chevron">▾</span>
    </div>

    <div class="accordion-body">
      <div style="display:grid;grid-template-columns:1fr 280px;gap:24px">

        <%-- Tabla de ítems --%>
        <div>
          <h4 style="margin-bottom:12px">Productos del Pedido</h4>
          <div class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Producto</th>
                  <th>Productor</th>
                  <th>Ubicación</th>
                  <th>Contacto</th>
                  <th style="text-align:right">Precio</th>
                  <th style="text-align:center">Cantidad</th>
                  <th style="text-align:right">Subtotal</th>
                </tr>
              </thead>
              <tbody>
                <% for (OrderItem item : order.getItems()) { %>
                <tr>
                  <td>
                    <div style="display:flex;align-items:center;gap:8px">
                      <img src="<%= item.getImage() != null ? item.getImage() : "" %>"
                           alt="<%= item.getName() %>"
                           onerror="this.style.display='none'"
                           style="width:36px;height:36px;object-fit:cover;border-radius:6px">
                      <%= item.getName() %>
                    </div>
                  </td>
                  <td class="text-sm"><%= item.getFarmer() %></td>
                  <td class="text-xs">
                    📍 <%= item.getLocation() != null ? item.getLocation() : "—" %>
                  </td>
                  <td class="text-xs">
                    📞 <%= item.getPhone() != null ? item.getPhone() : "—" %>
                  </td>
                  <td style="text-align:right;white-space:nowrap">
                    $<%= nf.format(item.getPrice()) %> / <%= item.getUnit() %>
                  </td>
                  <td style="text-align:center">
                    <%= (long) item.getQuantity() %> <%= item.getUnit() %>
                  </td>
                  <td style="text-align:right;white-space:nowrap">
                    $<%= nf.format((long)(item.getPrice() * item.getQuantity())) %> COP
                  </td>
                </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <%-- Tarjeta resumen del pedido --%>
        <div class="card" style="padding:20px">
          <h4 style="margin-bottom:12px">Información del Pedido</h4>
          <hr>

          <div class="text-sm text-muted" style="margin:10px 0 3px">Empresa</div>
          <div class="text-sm" style="margin-bottom:8px">
            <%= order.getBuyerInfo().getCompanyName() %>
          </div>

          <div class="text-sm text-muted" style="margin-bottom:3px">Contacto</div>
          <div class="text-sm" style="margin-bottom:8px">
            <%= order.getBuyerInfo().getContactName() %>
          </div>

          <div class="text-sm text-muted" style="margin-bottom:3px">Email</div>
          <div class="text-sm" style="margin-bottom:8px">
            <%= order.getBuyerInfo().getEmail() %>
          </div>

          <% if (order.getBuyerInfo().getPhone() != null
                 && !order.getBuyerInfo().getPhone().isEmpty()) { %>
          <div class="text-sm text-muted" style="margin-bottom:3px">Teléfono</div>
          <div class="text-sm" style="margin-bottom:8px">
            <%= order.getBuyerInfo().getPhone() %>
          </div>
          <% } %>

          <hr style="margin:12px 0">

          <div style="display:flex;justify-content:space-between;
                      font-size:0.85rem;margin-bottom:4px">
            <span>Subtotal:</span>
            <span>$<%= nf.format((long) order.getSubtotal()) %> COP</span>
          </div>
          <div style="display:flex;justify-content:space-between;
                      font-size:0.85rem;margin-bottom:8px">
            <span>IVA (19%):</span>
            <span>$<%= nf.format((long) order.getTax()) %> COP</span>
          </div>

          <hr style="margin:8px 0">

          <div style="display:flex;justify-content:space-between;
                      font-weight:700;color:var(--primary)">
            <span>Total:</span>
            <span>$<%= nf.format((long) order.getTotal()) %> COP</span>
          </div>
        </div>

      </div>
    </div>
  </div>
  <% } } %>

</div>

<%@ include file="WEB-INF/footer.jsp" %>
