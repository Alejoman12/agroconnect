<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.User" %>
<%
  // ── Guard: protege todas las páginas que incluyen este header ──
  User _user = (User) session.getAttribute("user");
  if (_user == null) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
  }

  // Contar ítems del carrito
  int _cartCount = 0;
  java.util.List<?> _cart = (java.util.List<?>) session.getAttribute("cart");
  if (_cart != null) {
    for (Object item : _cart) {
      try {
        java.lang.reflect.Method m = item.getClass().getMethod("getQuantity");
        double q = (double) m.invoke(item);
        _cartCount += (int) q;
      } catch (Exception ignored) {}
    }
  }

  // Página actual para resaltar el tab activo
  String _uri = request.getRequestURI();
  String _qs  = request.getQueryString() != null ? request.getQueryString() : "";

  boolean _isPOS      = _uri.contains("farmer-pos")     || _qs.contains("view=pos");
  boolean _isPublish  = _uri.contains("farmer-publish")  || _qs.contains("view=publish");
  boolean _isFOrders  = _uri.contains("farmer-orders");
  boolean _isCatalog  = _uri.contains("catalog")         || _qs.contains("view=catalog");
  boolean _isCart     = _uri.contains("cart.jsp")        || _uri.endsWith("/cart");
  boolean _isOrders   = _uri.contains("order-history");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AgroConnect POS</title>
  <link rel="stylesheet" href="<%= request.getContextPath() %>/css/styles.css">
</head>
<body>

<div id="appbar">
  <div class="appbar-top">
    <div class="appbar-logo">
      <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor"
           stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M7 20h10"/>
        <path d="M10 20c5.5-2.5.8-6.4 3-9"/>
        <path d="M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z"/>
        <path d="M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z"/>
      </svg>
      AgroConnect POS
    </div>
    <span class="appbar-user">
      <%= _user.getUsername() %>
      (<%= "farmer".equals(_user.getType()) ? "Campesino"
          : "distributor".equals(_user.getType()) ? "Distribuidor" : "Administrador" %>)
    </span>
    <a href="<%= request.getContextPath() %>/logout"
       class="btn btn-ghost btn-sm" style="color:#fff;margin-left:8px">
      ↩ Salir
    </a>
  </div>

  <%-- ── Tabs de navegación según rol ── --%>
  <% if ("admin".equals(_user.getType())) { %>
  <div class="tabs-bar">
    <a class="tab-btn active" href="<%= request.getContextPath() %>/admin">
      🛡️ Panel de Administración
    </a>
  </div>

  <% } else if ("farmer".equals(_user.getType())) { %>
  <div class="tabs-bar">
    <a class="tab-btn <%= _isPOS ? "active" : "" %>"
       href="<%= request.getContextPath() %>/products?view=pos">
      📊 Panel POS
    </a>
    <a class="tab-btn <%= _isPublish ? "active" : "" %>"
       href="<%= request.getContextPath() %>/products?view=publish">
      ➕ Publicar Producto
    </a>
    <a class="tab-btn <%= _isFOrders ? "active" : "" %>"
       href="<%= request.getContextPath() %>/orders">
      📋 Mis Pedidos
    </a>
  </div>

  <% } else { %>
  <div class="tabs-bar">
    <a class="tab-btn <%= _isCatalog ? "active" : "" %>"
       href="<%= request.getContextPath() %>/products?view=catalog">
      🏪 Catálogo
    </a>
    <a class="tab-btn <%= _isCart ? "active" : "" %>"
       href="<%= request.getContextPath() %>/cart">
      🛒 Carrito
      <% if (_cartCount > 0) { %><span class="tab-badge"><%= _cartCount %></span><% } %>
    </a>
    <a class="tab-btn <%= _isOrders ? "active" : "" %>"
       href="<%= request.getContextPath() %>/orders">
      🕐 Mis Pedidos
    </a>
  </div>
  <% } %>
</div>

<div id="main-content">
