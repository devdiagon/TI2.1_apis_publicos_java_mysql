<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Reportes</title></head>
<body>
    <h1>Reportes</h1>
    <%@ include file="/WEB-INF/vistas/_mensaje.jspf" %>

    <c:choose>
        <c:when test="${empty conteo}">
            <p>Aún no hay países; importe primero.</p>
        </c:when>
        <c:otherwise>
            <h2>Países por región</h2>
            <table border="1" cellpadding="4">
                <thead><tr><th>Región</th><th>Países</th></tr></thead>
                <tbody>
                    <c:forEach var="e" items="${conteo}">
                        <tr><td><c:out value="${e.key}"/></td><td align="right"><c:out value="${e.value}"/></td></tr>
                    </c:forEach>
                </tbody>
            </table>
            <p><strong>Región con más países:</strong> <c:out value="${regionTop}"/> (<c:out value="${regionTopTotal}"/>)</p>
            <p><strong>País más poblado:</strong> <c:out value="${masPoblado.nombre}"/> (<c:out value="${masPoblado.poblacion}"/> habitantes)</p>
        </c:otherwise>
    </c:choose>
    <p><a href="${pageContext.request.contextPath}/">Volver</a></p>
</body>
</html>
