<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
</div><%-- cierra #main-content --%>

<footer>
  © 2026 AgroConnect POS — Promoviendo la agricultura orgánica y sustentable
</footer>

<div id="toast-container"></div>

<%-- Flash message desde sesión (puesto por los servlets con flash()) --%>
<%
  String _flashMsg  = (String) session.getAttribute("flashMsg");
  String _flashType = (String) session.getAttribute("flashType");
  if (_flashMsg != null) {
    session.removeAttribute("flashMsg");
    session.removeAttribute("flashType");
    if (_flashType == null) _flashType = "success";
%>
<script>
(function(){
  const icons = { success:'✅', error:'❌', info:'ℹ️', warning:'⚠️' };
  const type  = '<%= _flashType %>';
  const msg   = '<%= _flashMsg.replace("\\", "\\\\").replace("'", "\\'").replace("\n","") %>';
  const el    = document.createElement('div');
  el.className = 'toast toast-' + type;
  el.innerHTML = '<span class="toast-icon">' + (icons[type]||'ℹ️') + '</span>'
               + '<div><div class="toast-title">' + msg + '</div></div>';
  const container = document.getElementById('toast-container');
  if (container) container.appendChild(el);
  setTimeout(() => el.remove(), 4500);
})();
</script>
<% } %>

</body>
</html>
