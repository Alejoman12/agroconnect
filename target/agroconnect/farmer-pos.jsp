<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Product, java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"farmer".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  List<Product> products = (List<Product>) request.getAttribute("products");
  if (products == null) products = new ArrayList<>();

  double totalValue    = 0;
  long   lowStockCount = 0;
  long   organicCount  = 0;
  for (Product p : products) {
    totalValue += p.getPrice() * p.getStock();
    if (p.getStock() < 10)  lowStockCount++;
    if (p.isOrganic())      organicCount++;
  }
  java.text.NumberFormat nf =
      java.text.NumberFormat.getInstance(new java.util.Locale("es","CO"));
  String[] CATS  = {"Frutas","Verduras","Hortalizas","Legumbres",
                    "Cereales","Tubérculos","Hierbas Aromáticas","Otros"};
  String[] UNITS = {"kg","lb","unidad","docena","caja","saco"};
%>

<div class="container">

  <div class="page-header">
    <h2>Panel de Administración — <%= _user.getUsername() %></h2>
    <p class="text-muted">Gestiona tu inventario y visualiza estadísticas</p>
  </div>

  <%-- Stats --%>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div>
        <div class="stat-label">Total Productos</div>
        <div class="stat-value"><%= products.size() %></div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">📦</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Valor Inventario</div>
        <div class="stat-value" style="font-size:1.2rem">
          $<%= nf.format((long) totalValue) %>
        </div>
      </div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">💰</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Stock Bajo</div>
        <div class="stat-value"
             style="color:<%= lowStockCount > 0 ? "var(--destructive)" : "var(--primary-light)" %>">
          <%= lowStockCount %>
        </div>
      </div>
      <div class="stat-icon"
           style="background:<%= lowStockCount > 0 ? "#fee2e2" : "#dcfce7" %>;
                  color:<%= lowStockCount > 0 ? "#b91c1c" : "#2d5f2e" %>">⚠️</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Productos Orgánicos</div>
        <div class="stat-value"><%= organicCount %></div>
      </div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">🌿</div>
    </div>
  </div>

  <%-- Tabla inventario --%>
  <div class="card">
    <div class="card-header"
         style="padding:20px 24px;border-bottom:1px solid var(--border)">
      <h3>Inventario de Productos</h3>
    </div>
    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>Producto</th>
            <th>Categoría</th>
            <th>Ubicación / Contacto</th>
            <th style="text-align:right">Precio</th>
            <th style="text-align:center">Stock</th>
            <th style="text-align:center">Tipo</th>
            <th style="text-align:right">Valor Total</th>
            <th style="text-align:center">Acciones</th>
          </tr>
        </thead>
        <tbody>
          <% if (products.isEmpty()) { %>
          <tr>
            <td colspan="8" class="text-center text-muted" style="padding:40px">
              No hay productos registrados. Ve a "Publicar Producto" para agregar el primero.
            </td>
          </tr>
          <% } else {
               for (Product p : products) {
                 String stockChip = p.getStock() < 10 ? "chip-red" : "chip-green";
          %>
          <tr>
            <td>
              <div style="display:flex;align-items:center;gap:10px">
                <img src="<%= p.getImage() != null ? p.getImage() : "" %>"
                     alt="<%= p.getName() %>"
                     onerror="this.style.display='none'"
                     style="width:44px;height:44px;object-fit:cover;
                            border-radius:8px;background:var(--muted)">
                <span><%= p.getName() %></span>
              </div>
            </td>
            <td><%= p.getCategory() %></td>
            <td>
              <div class="text-sm"><%= p.getLocation() != null ? p.getLocation() : "—" %></div>
              <div class="text-xs" style="color:var(--muted-fg)">
                <%= p.getPhone() != null ? p.getPhone() : "" %>
              </div>
            </td>
            <td style="text-align:right;white-space:nowrap">
              $<%= nf.format(p.getPrice()) %> / <%= p.getUnit() %>
            </td>
            <td style="text-align:center">
              <div style="display:flex;align-items:center;gap:6px;justify-content:center">
                <span class="chip <%= stockChip %>">
                  <%= (long) p.getStock() %> <%= p.getUnit() %>
                </span>
                <%-- +10 stock directamente a MySQL --%>
                <form action="<%= request.getContextPath() %>/products"
                      method="post" style="display:inline">
                  <input type="hidden" name="action"    value="addStock">
                  <input type="hidden" name="productId" value="<%= p.getId() %>">
                  <input type="hidden" name="amount"    value="10">
                  <button type="submit" class="btn btn-icon btn-ghost btn-sm"
                          title="Agregar 10 unidades">➕</button>
                </form>
              </div>
            </td>
            <td style="text-align:center">
              <% if (p.isOrganic()) { %>
                <span class="chip chip-green">Orgánico</span>
              <% } else { %>
                <span class="chip chip-outline">Convencional</span>
              <% } %>
            </td>
            <td style="text-align:right;white-space:nowrap">
              $<%= nf.format((long)(p.getPrice() * p.getStock())) %> COP
            </td>
            <td style="text-align:center;white-space:nowrap">
              <%-- Botón editar abre modal con datos del producto --%>
              <button class="btn btn-icon btn-ghost" title="Editar"
                onclick="openEditModal(
                  '<%= p.getId() %>',
                  '<%= p.getName().replace("'", "\\'").replace("\"","&quot;") %>',
                  '<%= p.getCategory() %>',
                  '<%= p.getPrice() %>',
                  '<%= p.getUnit() %>',
                  '<%= (long) p.getStock() %>',
                  '<%= p.getImage()    != null ? p.getImage()   .replace("'","\\'") : "" %>',
                  '<%= p.getLocation() != null ? p.getLocation().replace("'","\\'") : "" %>',
                  '<%= p.getPhone()    != null ? p.getPhone()   .replace("'","\\'") : "" %>',
                  <%= p.isOrganic() %>
                )">✏️</button>

              <%-- Eliminar: POST /products action=delete --%>
              <form action="<%= request.getContextPath() %>/products"
                    method="post" style="display:inline"
                    onsubmit="return confirm('¿Eliminar «<%= p.getName().replace("'","\\'") %>»?')">
                <input type="hidden" name="action"    value="delete">
                <input type="hidden" name="productId" value="<%= p.getId() %>">
                <button type="submit" class="btn btn-icon btn-ghost"
                        style="color:var(--destructive)" title="Eliminar">🗑️</button>
              </form>
            </td>
          </tr>
          <% } } %>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%-- ═══════════════════════════════════════════
     Modal: Editar Producto
     POST → /products action=update
     ═══════════════════════════════════════════ --%>
<div class="modal-overlay" id="modal-edit-product">
  <div class="modal">
    <div class="modal-header">
      <span class="modal-title">Editar Producto</span>
      <button class="modal-close"
              onclick="document.getElementById('modal-edit-product').classList.remove('open')">
        ✕
      </button>
    </div>

    <form action="<%= request.getContextPath() %>/products" method="post">
      <input type="hidden" name="action"    value="update">
      <input type="hidden" name="productId" id="ep-id">

      <div class="modal-body">
        <div class="form-row form-row-2" style="gap:14px;margin-bottom:14px">
          <div class="form-group">
            <label class="form-label">Nombre *</label>
            <input class="input" name="name" id="ep-name" required>
          </div>
          <div class="form-group">
            <label class="form-label">Categoría</label>
            <select class="select" name="category" id="ep-category">
              <% for (String c : CATS) { %><option><%= c %></option><% } %>
            </select>
          </div>
        </div>

        <div class="form-row form-row-3" style="gap:14px;margin-bottom:14px">
          <div class="form-group">
            <label class="form-label">Precio (COP) *</label>
            <input class="input" name="price" id="ep-price"
                   type="number" min="0" step="100" required>
          </div>
          <div class="form-group">
            <label class="form-label">Unidad</label>
            <select class="select" name="unit" id="ep-unit">
              <% for (String u : UNITS) { %><option><%= u %></option><% } %>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Stock</label>
            <input class="input" name="stock" id="ep-stock"
                   type="number" min="0" step="0.1" required>
          </div>
        </div>

        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">URL de imagen</label>
          <input class="input" name="image" id="ep-image"
                 placeholder="https://images.unsplash.com/...">
        </div>

        <div class="form-row form-row-2" style="gap:14px;margin-bottom:14px">
          <div class="form-group">
            <label class="form-label">Ubicación</label>
            <input class="input" name="location" id="ep-location">
          </div>
          <div class="form-group">
            <label class="form-label">Contacto</label>
            <input class="input" name="phone" id="ep-phone">
          </div>
        </div>

        <label class="switch-label">
          <input class="switch-input" type="checkbox" name="organic"
                 id="ep-organic" value="true">
          <span class="switch-track"></span>
          Producto Orgánico Certificado
        </label>
      </div>

      <div class="modal-footer">
        <button type="button" class="btn btn-secondary"
                onclick="document.getElementById('modal-edit-product').classList.remove('open')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary">Guardar Cambios</button>
      </div>
    </form>
  </div>
</div>

<script>
  function openEditModal(id, name, category, price, unit, stock, image, location, phone, organic) {
    document.getElementById('ep-id').value       = id;
    document.getElementById('ep-name').value     = name;
    document.getElementById('ep-price').value    = price;
    document.getElementById('ep-stock').value    = stock;
    document.getElementById('ep-image').value    = image;
    document.getElementById('ep-location').value = location;
    document.getElementById('ep-phone').value    = phone;
    document.getElementById('ep-organic').checked = organic;

    // Seleccionar categoría
    const catSel = document.getElementById('ep-category');
    for (let i = 0; i < catSel.options.length; i++) {
      catSel.options[i].selected = (catSel.options[i].value === category);
    }
    // Seleccionar unidad
    const unitSel = document.getElementById('ep-unit');
    for (let i = 0; i < unitSel.options.length; i++) {
      unitSel.options[i].selected = (unitSel.options[i].value === unit);
    }

    document.getElementById('modal-edit-product').classList.add('open');
  }

  document.getElementById('modal-edit-product').addEventListener('click', function(e) {
    if (e.target === this) this.classList.remove('open');
  });
</script>

<%@ include file="WEB-INF/footer.jsp" %>
