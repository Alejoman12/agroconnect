<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.agroconnect.model.User" %>
<%
  User user = (User) session.getAttribute("user");
  if (user == null) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
  }
  // Redirige al servlet correcto según el rol
  if ("admin".equals(user.getType())) {
    response.sendRedirect(request.getContextPath() + "/admin");
  } else if ("farmer".equals(user.getType())) {
    response.sendRedirect(request.getContextPath() + "/products?view=pos");
  } else {
    response.sendRedirect(request.getContextPath() + "/products?view=catalog");
  }
%>
