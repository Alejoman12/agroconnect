<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AgroConnect POS — Error</title>
  <link rel="stylesheet" href="css/styles.css">
</head>
<body style="display:flex;align-items:center;justify-content:center;min-height:100vh;
             background:linear-gradient(135deg,var(--primary) 0%,var(--primary-light) 100%)">
  <div style="background:#fff;border-radius:20px;padding:48px 40px;max-width:440px;
              width:100%;text-align:center;box-shadow:0 16px 48px rgba(0,0,0,.2)">
    <div style="font-size:3.5rem;margin-bottom:16px">🌿</div>
    <h2 style="margin-bottom:8px">Algo salió mal</h2>
    <p style="color:var(--muted-fg);margin-bottom:24px">
      <%= request.getAttribute("javax.servlet.error.message") != null
          ? request.getAttribute("javax.servlet.error.message")
          : "Ha ocurrido un error inesperado. Por favor intenta de nuevo." %>
    </p>
    <a href="<%= request.getContextPath() %>/dashboard.jsp"
       class="btn btn-primary" style="margin-right:8px">Ir al inicio</a>
    <a href="javascript:history.back()" class="btn btn-secondary">Volver</a>
  </div>
</body>
</html>
