<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Buscar en la API</title></head>
<body>
    <h1>Buscar un país en la API</h1>
    <%@ include file="/WEB-INF/vistas/_mensaje.jspf" %>

    <form method="get" action="${pageContext.request.contextPath}/paises/buscar-api">
        <label>Nombre común (en inglés)
            <input type="text" name="nombre" value="<c:out value='${nombre}'/>"></label>
        <button type="submit">Buscar</button>
        <a href="${pageContext.request.contextPath}/">Volver</a>
    </form>

    <c:if test="${resultados != null}">
        <c:choose>
            <c:when test="${empty resultados}">
                <p>No se encontraron países con ese nombre.</p>
            </c:when>
            <c:otherwise>
                <table border="1" cellpadding="4">
                    <thead>
                        <tr><th>Nombre</th><th>Capital</th><th>Región</th><th>Población</th><th>Moneda</th><th></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${resultados}">
                            <tr>
                                <td><c:out value="${p.nombre}"/></td>
                                <td><c:out value="${p.capital}"/></td>
                                <td><c:out value="${p.region}"/></td>
                                <td align="right"><c:out value="${p.poblacion}"/></td>
                                <td><c:out value="${p.moneda}"/></td>
                                <td>
                                    <form method="post" action="${pageContext.request.contextPath}/paises/guardar">
                                        <input type="hidden" name="nombre" value="<c:out value='${p.nombre}'/>">
                                        <input type="hidden" name="capital" value="<c:out value='${p.capital}'/>">
                                        <input type="hidden" name="region" value="<c:out value='${p.region}'/>">
                                        <input type="hidden" name="poblacion" value="<c:out value='${p.poblacion}'/>">
                                        <input type="hidden" name="moneda" value="<c:out value='${p.moneda}'/>">
                                        <button type="submit">Guardar en la base de datos</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </c:if>
</body>
</html>
