<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Product, java.util.List, java.util.ArrayList,
                 java.util.LinkedHashSet, java.util.Set" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"distributor".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }

  List<Product> products = (List<Product>) request.getAttribute("products");
  if (products == null) products = new ArrayList<>();

  // Parámetros de filtro (vienen del GET del ProductServlet)
  String searchTerm     = request.getParameter("search")   != null ? request.getParameter("search")   : "";
  String categoryFilter = request.getParameter("category") != null ? request.getParameter("category") : "Todas";
  boolean organicOnly   = "true".equals(request.getParameter("organic"));

  // Categorías únicas
  Set<String> cats = new LinkedHashSet<>();
  cats.add("Todas");
  for (Product p : products) {
    if (p.getCategory() != null) cats.add(p.getCategory());
  }

  // Filtrado en Java (el servlet ya devuelve todos; filtramos aquí para no duplicar lógica)
  List<Product> filtered = new ArrayList<>();
  for (Product p : products) {
    boolean matchSearch = searchTerm.isEmpty()
        || p.getName().toLowerCase().contains(searchTerm.toLowerCase())
        || p.getFarmer().toLowerCase().contains(searchTerm.toLowerCase())
        || (p.getLocation() != null && p.getLocation().toLowerCase().contains(searchTerm.toLowerCase()));
    boolean matchCat = "Todas".equals(categoryFilter) || categoryFilter.equals(p.getCategory());
    boolean matchOrg = !organicOnly || p.isOrganic();
    if (matchSearch && matchCat && matchOrg) filtered.add(p);
  }

  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
%>

<div class="container">

  <div class="page-header">
    <h2>Catálogo de Productos Agrícolas</h2>
  </div>

  <%-- Filtros: GET al mismo servlet para preservar la lista completa --%>
  <div class="filter-bar">
    <form method="get" action="<%= request.getContextPath() %>/products">
      <input type="hidden" name="view" value="catalog">
      <div class="filter-row">
        <div class="form-group" style="flex:2;min-width:200px">
          <label class="form-label">🔍 Buscar</label>
          <input class="input" name="search" value="<%= searchTerm %>"
                 placeholder="Nombre, productor o ubicación...">
        </div>
        <div class="form-group" style="flex:1;min-width:140px">
          <label class="form-label">Categoría</label>
          <select class="select" name="category">
            <% for (String c : cats) { %>
            <option <%= c.equals(categoryFilter) ? "selected" : "" %>><%= c %></option>
            <% } %>
          </select>
        </div>
        <div class="form-group" style="flex:0;padding-top:24px">
          <label class="switch-label">
            <input class="switch-input" type="checkbox" name="organic"
                   value="true" <%= organicOnly ? "checked" : "" %>
                   onchange="this.form.submit()">
            <span class="switch-track"></span>
            Solo Orgánicos
          </label>
        </div>
        <div class="form-group" style="flex:0;padding-top:24px;display:flex;gap:8px">
          <button type="submit" class="btn btn-primary btn-sm">Filtrar</button>
          <a href="<%= request.getContextPath() %>/products?view=catalog"
             class="btn btn-secondary btn-sm">Limpiar</a>
        </div>
      </div>
    </form>
  </div>

  <p class="text-muted" style="margin-bottom:20px">
    <%= filtered.size() %> producto<%= filtered.size() != 1 ? "s" : "" %>
    disponible<%= filtered.size() != 1 ? "s" : "" %>
  </p>

  <% if (filtered.isEmpty()) { %>
  <div class="empty-state">
    <div class="empty-icon">🔍</div>
    <h3>No se encontraron productos</h3>
    <p>Intenta ajustar los filtros de búsqueda</p>
  </div>

  <% } else { %>
  <div class="grid-3">
    <% for (Product p : filtered) { %>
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
        <div class="pc-location">📍 <%= p.getLocation() != null ? p.getLocation() : "—" %></div>
        <div class="pc-phone">📞 <%= p.getPhone() != null ? p.getPhone() : "—" %></div>
        <div class="pc-footer">
          <div class="pc-price">
            $<%= nf.format(p.getPrice()) %> COP / <%= p.getUnit() %>
          </div>
          <div class="pc-stock">
            Disponible: <%= (long) p.getStock() %> <%= p.getUnit() %>
          </div>
          <%-- POST /cart action=add --%>
          <form action="<%= request.getContextPath() %>/cart" method="post">
            <input type="hidden" name="action"    value="add">
            <input type="hidden" name="productId" value="<%= p.getId() %>">
            <button type="submit" class="btn btn-primary w-full btn-sm"
                    <%= p.getStock() <= 0 ? "disabled" : "" %>>
              🛒 <%= p.getStock() <= 0 ? "Agotado" : "Agregar al Carrito" %>
            </button>
          </form>
        </div>
      </div>
    </div>
    <% } %>
  </div>
  <% } %>

</div>

<%@ include file="WEB-INF/footer.jsp" %>
