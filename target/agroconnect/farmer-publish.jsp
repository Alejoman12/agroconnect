<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Product, com.agroconnect.model.Account,
                 java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"farmer".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  List<Product> farmerProducts = (List<Product>) request.getAttribute("farmerProducts");
  if (farmerProducts == null) farmerProducts = new ArrayList<>();

  Account farmerAccount = (Account) request.getAttribute("farmerAccount");
  String farmerLocation = (farmerAccount != null && farmerAccount.getLocation() != null)
                          ? farmerAccount.getLocation() : "No configurada";
  String farmerPhone    = (farmerAccount != null && farmerAccount.getPhone() != null)
                          ? farmerAccount.getPhone() : "No configurado";

  String[] CATS  = {"Frutas","Verduras","Hortalizas","Legumbres",
                    "Cereales","Tubérculos","Hierbas Aromáticas","Otros"};
  String[] UNITS = {"kg","lb","unidad","docena","caja","saco"};
  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
%>

<div class="container">

  <%-- Formulario publicar producto --%>
  <div class="card" style="margin-bottom:28px">
    <div class="card-body">
      <h2 style="display:flex;align-items:center;gap:10px;margin-bottom:20px">
        ➕ Publicar Nuevo Producto
      </h2>

      <div class="alert alert-success" style="margin-bottom:20px">
        <div>
          <strong>Tu ubicación:</strong> <%= farmerLocation %>
          &nbsp;|&nbsp;
          <strong>Tu contacto:</strong> <%= farmerPhone %>
        </div>
        <div class="text-xs" style="margin-top:4px">
          Esta información se agregará automáticamente a tus productos
        </div>
      </div>

      <form action="<%= request.getContextPath() %>/products" method="post">
        <input type="hidden" name="action" value="create">

        <div class="form-row form-row-2" style="gap:16px;margin-bottom:16px">
          <div class="form-group">
            <label class="form-label">Nombre del Producto *</label>
            <input class="input" name="name"
                   placeholder="ej. Tomates orgánicos" required>
          </div>
          <div class="form-group">
            <label class="form-label">Categoría</label>
            <select class="select" name="category">
              <% for (String c : CATS) { %><option><%= c %></option><% } %>
            </select>
          </div>
        </div>

        <div class="form-row form-row-3" style="gap:16px;margin-bottom:16px">
          <div class="form-group">
            <label class="form-label">Precio (COP) *</label>
            <input class="input" name="price"
                   type="number" min="0" step="100"
                   placeholder="15000" required>
          </div>
          <div class="form-group">
            <label class="form-label">Unidad</label>
            <select class="select" name="unit">
              <% for (String u : UNITS) { %><option><%= u %></option><% } %>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Stock Disponible *</label>
            <input class="input" name="stock"
                   type="number" min="0" step="0.1"
                   placeholder="50" required>
          </div>
        </div>

        <div class="form-group" style="margin-bottom:16px">
          <label class="form-label">🔗 URL de Imagen</label>
          <input class="input" name="image"
                 placeholder="https://images.unsplash.com/photo-...">
        </div>

        <div style="margin-bottom:20px">
          <label class="switch-label">
            <input class="switch-input" type="checkbox" name="organic"
                   value="true" checked>
            <span class="switch-track"></span>
            Producto Orgánico Certificado
          </label>
        </div>

        <button type="submit" class="btn btn-primary btn-lg w-full">
          ➕ Publicar Producto
        </button>
      </form>
    </div>
  </div>

  <%-- Grid de productos ya publicados --%>
  <% if (!farmerProducts.isEmpty()) { %>
  <h3 style="margin-bottom:16px">
    Mis Productos Publicados (<%= farmerProducts.size() %>)
  </h3>
  <div class="grid-3">
    <% for (Product p : farmerProducts) { %>
    <div class="product-card">
      <img src="<%= p.getImage() != null ? p.getImage() : "" %>"
           alt="<%= p.getName() %>" onerror="this.style.display='none'">
      <div class="pc-body">
        <div class="pc-chips">
          <span class="chip chip-primary"><%= p.getCategory() %></span>
          <% if (p.isOrganic()) { %>
          <span class="chip chip-green">🌱 Orgánico</span>
          <% } %>
        </div>
        <div class="pc-name"><%= p.getName() %></div>
        <div class="pc-farmer">Productor: <%= p.getFarmer() %></div>
        <div class="pc-location">
          📍 <%= p.getLocation() != null ? p.getLocation() : "—" %>
        </div>
        <div class="pc-phone">
          📞 <%= p.getPhone() != null ? p.getPhone() : "—" %>
        </div>
        <div class="pc-footer">
          <div class="pc-price">
            $<%= nf.format(p.getPrice()) %> COP / <%= p.getUnit() %>
          </div>
          <div class="pc-stock">
            Disponible: <%= (long) p.getStock() %> <%= p.getUnit() %>
          </div>
        </div>
      </div>
    </div>
    <% } %>
  </div>
  <% } %>

</div>

<%@ include file="WEB-INF/footer.jsp" %>
