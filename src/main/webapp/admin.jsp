<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.Account, java.util.List, java.util.ArrayList" %>
<%@ include file="WEB-INF/header.jsp" %>
<%
  if (!"admin".equals(_user.getType())) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  List<Account> accounts = (List<Account>) request.getAttribute("accounts");
  if (accounts == null) accounts = new ArrayList<>();

  long farmerCount = 0, distCount = 0, activeCount = 0;
  for (Account a : accounts) {
    if ("farmer".equals(a.getType()))      farmerCount++;
    if ("distributor".equals(a.getType())) distCount++;
    if (a.isActive())                      activeCount++;
  }
  java.text.SimpleDateFormat sdf =
      new java.text.SimpleDateFormat("dd/MM/yyyy", new java.util.Locale("es","CO"));
%>

<div class="container">

  <div class="page-header flex justify-between items-center"
       style="flex-wrap:wrap;gap:12px">
    <div>
      <h2>Panel de Administración</h2>
      <p class="text-muted">Gestiona las cuentas de campesinos y distribuidores</p>
    </div>
    <button class="btn btn-primary"
            onclick="document.getElementById('modal-create-account').classList.add('open')">
      ➕ Crear Cuenta
    </button>
  </div>

  <%-- ── Stats ── --%>
  <div class="grid-4" style="margin-bottom:28px">
    <div class="stat-card">
      <div>
        <div class="stat-label">Total Cuentas</div>
        <div class="stat-value"><%= accounts.size() %></div>
      </div>
      <div class="stat-icon" style="background:#dcfce7;color:#2d5f2e">👥</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Campesinos</div>
        <div class="stat-value"><%= farmerCount %></div>
      </div>
      <div class="stat-icon" style="background:#d1fae5;color:#059669">🌱</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Distribuidores</div>
        <div class="stat-value"><%= distCount %></div>
      </div>
      <div class="stat-icon" style="background:#dbeafe;color:#1d4ed8">🏪</div>
    </div>
    <div class="stat-card">
      <div>
        <div class="stat-label">Cuentas Activas</div>
        <div class="stat-value"><%= activeCount %></div>
      </div>
      <div class="stat-icon" style="background:#e0f2fe;color:#0284c7">✅</div>
    </div>
  </div>

  <%-- ── Tabla de cuentas ── --%>
  <div class="card">
    <div class="card-header"
         style="padding:20px 24px;border-bottom:1px solid var(--border)">
      <h3>Cuentas Registradas</h3>
    </div>
    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Usuario</th>
            <th>Tipo</th>
            <th>Ubicación / Contacto</th>
            <th>Fecha Creación</th>
            <th style="text-align:center">Estado</th>
            <th style="text-align:center">Acciones</th>
          </tr>
        </thead>
        <tbody>
          <% if (accounts.isEmpty()) { %>
          <tr>
            <td colspan="7" class="text-center text-muted" style="padding:40px">
              No hay cuentas registradas. Crea la primera cuenta para comenzar.
            </td>
          </tr>
          <% } else {
               for (Account a : accounts) { %>
          <tr>
            <td class="text-muted text-xs">#<%= a.getId() %></td>
            <td><strong><%= a.getUsername() %></strong></td>
            <td>
              <% if ("farmer".equals(a.getType())) { %>
                <span class="chip chip-green">🌱 Campesino</span>
              <% } else { %>
                <span class="chip chip-blue">🏪 Distribuidor</span>
              <% } %>
            </td>
            <td>
              <% if ("farmer".equals(a.getType())) { %>
                <div class="text-sm">
                  <%= a.getLocation() != null && !a.getLocation().isEmpty()
                      ? a.getLocation() : "—" %>
                </div>
                <div class="text-xs" style="color:var(--muted-fg)">
                  <%= a.getPhone() != null && !a.getPhone().isEmpty()
                      ? a.getPhone() : "Sin teléfono" %>
                </div>
              <% } else { %>
                <span class="text-muted">—</span>
              <% } %>
            </td>
            <td class="text-sm">
              <%= a.getCreatedAt() != null ? sdf.format(a.getCreatedAt()) : "—" %>
            </td>
            <td style="text-align:center">
              <%-- Toggle activo/inactivo: POST /admin action=toggle --%>
              <form action="<%= request.getContextPath() %>/admin"
                    method="post" style="display:inline">
                <input type="hidden" name="action"    value="toggle">
                <input type="hidden" name="accountId" value="<%= a.getId() %>">
                <button type="submit"
                        class="chip <%= a.isActive() ? "chip-green" : "chip-gray" %>"
                        style="border:none;cursor:pointer;font-family:inherit"
                        title="Clic para cambiar estado">
                  <%= a.isActive() ? "✓ Activa" : "✗ Inactiva" %>
                </button>
              </form>
            </td>
            <td style="text-align:center">
              <%-- Eliminar: POST /admin action=delete --%>
              <form action="<%= request.getContextPath() %>/admin"
                    method="post" style="display:inline"
                    onsubmit="return confirm('¿Eliminar la cuenta «<%= a.getUsername() %>» (ID <%= a.getId() %>)?')">
                <input type="hidden" name="action"    value="delete">
                <input type="hidden" name="accountId" value="<%= a.getId() %>">
                <button type="submit"
                        class="btn btn-icon btn-ghost"
                        style="color:var(--destructive)" title="Eliminar">
                  🗑️
                </button>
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
     Modal: Crear Nueva Cuenta
     POST → /admin action=create
     ═══════════════════════════════════════════ --%>
<div class="modal-overlay" id="modal-create-account">
  <div class="modal">
    <div class="modal-header">
      <span class="modal-title">Crear Nueva Cuenta</span>
      <button class="modal-close"
              onclick="document.getElementById('modal-create-account').classList.remove('open')">
        ✕
      </button>
    </div>

    <form action="<%= request.getContextPath() %>/admin" method="post">
      <input type="hidden" name="action" value="create">

      <div class="modal-body">

        <div class="alert alert-info" style="margin-bottom:16px">
          ℹ️ Los datos de acceso serán enviados al usuario.
        </div>

        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Nombre de Usuario *</label>
          <input class="input" name="username"
                 placeholder="ej. finca_elverde" required autocomplete="off">
        </div>

        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Contraseña *</label>
          <input class="input" name="password" type="password"
                 placeholder="Mínimo 4 caracteres" minlength="4" required>
        </div>

        <div class="form-group" style="margin-bottom:14px">
          <label class="form-label">Tipo de Cuenta</label>
          <select class="select" name="type" id="modal-type-select"
                  onchange="toggleFarmerFields(this.value)">
            <option value="farmer">🌱 Campesino</option>
            <option value="distributor">🏪 Distribuidor</option>
          </select>
        </div>

        <div id="farmer-extra-fields">
          <div class="form-group" style="margin-bottom:14px">
            <label class="form-label">Ubicación (Vereda / Municipio) *</label>
            <input class="input" name="location" id="input-location"
                   placeholder="ej. Vereda La Pradera, Cajicá">
          </div>
          <div class="form-group" style="margin-bottom:6px">
            <label class="form-label">Número de Contacto *</label>
            <input class="input" name="phone" id="input-phone"
                   placeholder="+57 310 123 4567">
          </div>
        </div>

      </div>

      <div class="modal-footer">
        <button type="button" class="btn btn-secondary"
                onclick="document.getElementById('modal-create-account').classList.remove('open')">
          Cancelar
        </button>
        <button type="submit" class="btn btn-primary">Crear Cuenta</button>
      </div>
    </form>
  </div>
</div>

<script>
  function toggleFarmerFields(type) {
    const block    = document.getElementById('farmer-extra-fields');
    const location = document.getElementById('input-location');
    const phone    = document.getElementById('input-phone');
    const show     = (type === 'farmer');
    block.style.display    = show ? '' : 'none';
    location.required      = show;
    phone.required         = show;
  }

  // Cerrar modal al hacer clic fuera
  document.getElementById('modal-create-account').addEventListener('click', function(e) {
    if (e.target === this) this.classList.remove('open');
  });
</script>

<%@ include file="WEB-INF/footer.jsp" %>
