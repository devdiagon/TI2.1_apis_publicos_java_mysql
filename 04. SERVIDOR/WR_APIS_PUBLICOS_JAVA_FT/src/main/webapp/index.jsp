<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>APIs públicas Java</title>
</head>
<body>
    <h1>APIs públicas Java + MySQL</h1>
    <%-- Vista provisional sin estilo: se reemplazará con el frontend --%>
    <%@ include file="/WEB-INF/vistas/_mensaje.jspf" %>
    <form method="post" action="${pageContext.request.contextPath}/paises/importar">
        <button type="submit">Importar países</button>
    </form>
    <ul>
        <li><a href="${pageContext.request.contextPath}/paises">Ver países</a></li>
        <li><a href="${pageContext.request.contextPath}/paises/buscar-api">Buscar en la API</a></li>
        <li><a href="${pageContext.request.contextPath}/paises/nuevo">Nuevo país</a></li>
        <li><a href="${pageContext.request.contextPath}/reportes">Reportes</a></li>
    </ul>
</body>
</html>
