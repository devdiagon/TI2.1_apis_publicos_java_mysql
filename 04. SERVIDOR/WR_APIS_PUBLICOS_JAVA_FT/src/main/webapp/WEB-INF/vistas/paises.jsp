<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Países</title></head>
<body>
    <h1>Países</h1>
    <%@ include file="/WEB-INF/vistas/_mensaje.jspf" %>

    <form method="get" action="${pageContext.request.contextPath}/paises">
        <label>Región
            <select name="region">
                <option value="">Todas</option>
                <c:forEach var="r" items="${regiones}">
                    <option value="${r.key}" ${r.key == region ? 'selected' : ''}><c:out value="${r.value}"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Nombre <input type="text" name="texto" value="<c:out value='${texto}'/>"></label>
        <button type="submit">Buscar</button>
    </form>

    <p><c:out value="${paises.size()}"/> país(es) &middot;
        <a href="${pageContext.request.contextPath}/paises/nuevo">Nuevo país</a> &middot;
        <a href="${pageContext.request.contextPath}/">Volver</a></p>

    <table border="1" cellpadding="4">
        <thead>
            <tr><th>Nombre</th><th>Capital</th><th>Región</th><th>Población</th><th>Moneda</th></tr>
        </thead>
        <tbody>
            <c:forEach var="p" items="${paises}">
                <tr>
                    <td><a href="${pageContext.request.contextPath}/paises/${p.id}"><c:out value="${p.nombre}"/></a></td>
                    <td><c:out value="${p.capital}"/></td>
                    <td><c:out value="${p.region}"/></td>
                    <td align="right"><c:out value="${p.poblacion}"/></td>
                    <td><c:out value="${p.moneda}"/></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</body>
</html>
