<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Order, com.agroconnect.model.OrderItem,
                 java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"farmer".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  String farmerName = _user.getUsername();

  List<Order> farmerOrders = (List<Order>) request.getAttribute("farmerOrders");
  if (farmerOrders == null) farmerOrders = new ArrayList<>();

  long delivering = 0, inTransit = 0, preparing = 0, delivered = 0;
  for (Order o : farmerOrders) {
    String ds = o.getDeliveryStatus();
    if ("delivered".equals(ds))  delivered++;
    if ("in_transit".equals(ds)) inTransit++;
    if ("preparing".equals(ds))  preparing++;
  }

  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
  java.text.SimpleDateFormat sdf =
      new java.text.SimpleDateFormat("d 'de' MMMM yyyy, HH:mm",
                                     new java.util.Locale("es","CO"));

  // Mapas de labels y chip classes
  java.util.Map<String,String> dsLabel = new java.util.LinkedHashMap<>();
  dsLabel.put("pending",   "Pendiente");
  dsLabel.put("preparing", "Preparando");
  dsLabel.put("in_transit","En Camino");
  dsLabel.put("delivered", "Entregado");

  java.util.Map<String,String> dsChip = new java.util.HashMap<>();
  dsChip.put("pending",   "chip-gray");
  dsChip.put("preparing", "chip-blue");
  dsChip.put("in_transit","chip-orange");
  dsChip.put("delivered", "chip-green");
%>

<div class="container">

  <div class="page-header">
    <h2>Mis Pedidos — <%= farmerName %></h2>
  </div>

  <%-- Stats --%>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div>
        <div class="stat-label">Total Pedidos</div>
        <div class="stat-value"><%= farmerOrders.size() %></div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">📦</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Preparando</div>
        <div class="stat-value" style="color:var(--info)"><%= preparing %></div>
      </div>
      <div class="stat-icon" style="background:#dbeafe;color:#1d4ed8">📦</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">En Camino</div>
        <div class="stat-value" style="color:var(--warning)"><%= inTransit %></div>
      </div>
      <div class="stat-icon" style="background:#ffedd5;color:#c2410c">🚚</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Entregados</div>
        <div class="stat-value" style="color:var(--primary-light)"><%= delivered %></div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">✅</div>
    </div>
  </div>

  <% if (farmerOrders.isEmpty()) { %>
  <div class="card">
    <div class="empty-state">
      <div class="empty-icon">📦</div>
      <h3>No hay pedidos registrados</h3>
      <p>Cuando los distribuidores compren tus productos aparecerán aquí</p>
    </div>
  </div>

  <% } else {
       for (Order order : farmerOrders) {

         // Solo los ítems de este campesino
         List<OrderItem> myItems = new ArrayList<>();
         for (OrderItem it : order.getItems()) {
           if (farmerName.equals(it.getFarmer())) myItems.add(it);
         }
         double myTotal = 0;
         for (OrderItem it : myItems) myTotal += it.getPrice() * it.getQuantity();

         String ds      = order.getDeliveryStatus() != null
                          ? order.getDeliveryStatus() : "pending";
         String chipCls = dsChip.getOrDefault(ds, "chip-gray");
         String chipLbl = dsLabel.getOrDefault(ds, ds);
  %>
  <div class="accordion" id="fo-<%= order.getId() %>">
    <div class="accordion-header"
         onclick="this.closest('.accordion').classList.toggle('open')">
      <div style="display:flex;align-items:center;gap:20px;flex:1;flex-wrap:wrap">
        <div>
          <div class="font-semibold">Pedido #<%= order.getOrderNumber() %></div>
          <div class="text-muted text-xs">
            <%= order.getDate() != null ? sdf.format(order.getDate()) : "—" %>
          </div>
        </div>
        <span class="chip <%= chipCls %>"><%= chipLbl %></span>
      </div>
      <div style="text-align:right;margin-right:8px">
        <div class="text-xs text-muted">Tus productos</div>
        <div class="font-semibold text-primary">
          $<%= nf.format((long) myTotal) %> COP
        </div>
      </div>
      <span class="accordion-chevron">▾</span>
    </div>

    <div class="accordion-body">
      <div style="display:grid;grid-template-columns:1fr 320px;gap:24px">

        <%-- Tabla de ítems --%>
        <div>
          <h4 style="margin-bottom:12px">Tus productos en este pedido</h4>
          <div class="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Producto</th>
                  <th style="text-align:right">Precio</th>
                  <th style="text-align:center">Cantidad</th>
                  <th style="text-align:right">Subtotal</th>
                </tr>
              </thead>
              <tbody>
                <% for (OrderItem it : myItems) { %>
                <tr>
                  <td>
                    <div style="display:flex;align-items:center;gap:8px">
                      <img src="<%= it.getImage() != null ? it.getImage() : "" %>"
                           alt="<%= it.getName() %>"
                           onerror="this.style.display='none'"
                           style="width:36px;height:36px;object-fit:cover;border-radius:6px">
                      <%= it.getName() %>
                    </div>
                  </td>
                  <td style="text-align:right;white-space:nowrap">
                    $<%= nf.format(it.getPrice()) %> / <%= it.getUnit() %>
                  </td>
                  <td style="text-align:center">
                    <%= (long) it.getQuantity() %> <%= it.getUnit() %>
                  </td>
                  <td style="text-align:right;white-space:nowrap">
                    $<%= nf.format((long)(it.getPrice() * it.getQuantity())) %> COP
                  </td>
                </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <%-- Panel de estado + info comprador --%>
        <div class="card" style="padding:20px">
          <h4 style="margin-bottom:12px">Estado de Entrega</h4>
          <hr>

          <%-- Selector de estado → POST /orders action=updateDelivery --%>
          <form action="<%= request.getContextPath() %>/orders"
                method="post" style="margin:16px 0">
            <input type="hidden" name="action"  value="updateDelivery">
            <input type="hidden" name="orderId" value="<%= order.getId() %>">
            <div class="form-group">
              <label class="form-label">Cambiar Estado</label>
              <select class="select" name="deliveryStatus"
                      onchange="this.form.submit()">
                <% for (java.util.Map.Entry<String,String> e : dsLabel.entrySet()) { %>
                <option value="<%= e.getKey() %>"
                  <%= e.getKey().equals(ds) ? "selected" : "" %>>
                  <%= e.getValue() %>
                </option>
                <% } %>
              </select>
            </div>
          </form>

          <hr>
          <h4 style="margin:12px 0 10px">Información del Comprador</h4>
          <div class="text-sm text-muted" style="margin-bottom:3px">Empresa</div>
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
          <div class="text-sm"><%= order.getBuyerInfo().getPhone() %></div>
          <% } %>
        </div>
      </div>
    </div>
  </div>
  <% } } %>

</div>

<%@ include file="WEB-INF/footer.jsp" %>
