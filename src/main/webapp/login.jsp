<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.User" %>
<%
  // If already logged in, redirect to dashboard
  User sessionUser = (User) session.getAttribute("user");
  if (sessionUser != null) {
    response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
    return;
  }
  String errorMsg = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AgroConnect POS — Iniciar Sesión</title>
  <link rel="stylesheet" href="css/styles.css">
</head>
<body>

<div id="login-view">
  <div class="login-card">

    <div class="login-logo">
      <svg width="52" height="52" viewBox="0 0 24 24" fill="none" stroke="currentColor"
           stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
           style="color:var(--primary)">
        <path d="M7 20h10"/>
        <path d="M10 20c5.5-2.5.8-6.4 3-9"/>
        <path d="M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z"/>
        <path d="M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z"/>
      </svg>
      <h1>AgroConnect POS</h1>
      <p>Conectando el campo con la ciudad</p>
    </div>

    <% if (errorMsg != null) { %>
    <div class="alert alert-error" style="margin-bottom:16px">
      ❌ <%= errorMsg %>
    </div>
    <% } %>

    <hr class="login-divider">

    <form action="<%= request.getContextPath() %>/login" method="post">

      <div class="form-group" style="margin-bottom:20px">
        <label class="form-label">Tipo de cuenta:</label>
        <div class="toggle-group" id="type-toggle">
          <button type="button" class="toggle-btn active" data-type="farmer"
                  onclick="selectType('farmer')">
            🌱 Campesino
          </button>
          <button type="button" class="toggle-btn" data-type="distributor"
                  onclick="selectType('distributor')">
            🏪 Distribuidor
          </button>
          <button type="button" class="toggle-btn" data-type="admin"
                  onclick="selectType('admin')">
            🛡️ Admin
          </button>
        </div>
        <input type="hidden" name="userType" id="userType" value="farmer">
      </div>

      <div class="form-group" style="margin-bottom:14px">
        <label class="form-label" for="username">Usuario</label>
        <input class="input" type="text" id="username" name="username"
               placeholder="ej. demo_farmer" required autocomplete="username">
      </div>

      <div class="form-group" style="margin-bottom:20px">
        <label class="form-label" for="password">Contraseña</label>
        <input class="input" type="password" id="password" name="password"
               placeholder="••••••" required autocomplete="current-password">
      </div>

      <button type="submit" class="btn btn-primary w-full btn-lg">
        Iniciar Sesión
      </button>

    </form>

    <p class="login-hint" id="login-hint">
      Demo: usuario "demo_farmer" / contraseña "1234"
    </p>
  </div>
</div>

<div id="toast-container"></div>

<script>
  function selectType(type) {
    document.getElementById('userType').value = type;
    document.querySelectorAll('#type-toggle .toggle-btn').forEach(b => {
      b.classList.toggle('active', b.dataset.type === type);
    });
    const hints = {
      farmer:      'Demo: usuario "demo_farmer" / contraseña "1234"',
      distributor: 'Demo: usuario "demo_distributor" / contraseña "1234"',
      admin:       'Admin: usuario "admin" / contraseña "admin123"'
    };
    document.getElementById('login-hint').textContent = hints[type];
  }
</script>
</body>
</html>
