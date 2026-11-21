<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>País</title></head>
<body>
    <h1><c:out value="${pais.id > 0 ? 'Editar país' : 'Nuevo país'}"/></h1>
    <%@ include file="/WEB-INF/vistas/_mensaje.jspf" %>

    <form method="post" action="${pageContext.request.contextPath}/paises/guardar">
        <c:if test="${pais.id > 0}"><input type="hidden" name="id" value="${pais.id}"></c:if>
        <p><label>Nombre<br><input type="text" name="nombre" maxlength="100" value="<c:out value='${pais.nombre}'/>"></label></p>
        <p><label>Capital<br><input type="text" name="capital" maxlength="100" value="<c:out value='${pais.capital}'/>"></label></p>
        <p><label>Región<br>
            <select name="region">
                <option value="">Seleccione…</option>
                <c:forEach var="r" items="${regiones}">
                    <option value="${r.key}" ${r.key == pais.region ? 'selected' : ''}><c:out value="${r.value}"/></option>
                </c:forEach>
                <c:if test="${not empty pais.region and empty regiones[pais.region]}">
                    <option value="<c:out value='${pais.region}'/>" selected><c:out value="${pais.region}"/></option>
                </c:if>
            </select></label></p>
        <p><label>Población<br><input type="text" name="poblacion" inputmode="numeric" value="<c:out value='${pais.poblacion >= 0 and (pais.id > 0 or pais.nombre != null) ? pais.poblacion : ""}'/>"></label></p>
        <p><label>Moneda<br><input type="text" name="moneda" maxlength="100" value="<c:out value='${pais.moneda}'/>"></label></p>
        <button type="submit">Guardar</button>
        <a href="${pageContext.request.contextPath}/paises">Cancelar</a>
    </form>

    <c:if test="${pais.id > 0}">
        <form method="post" action="${pageContext.request.contextPath}/paises/eliminar"
              onsubmit="return confirm('¿Eliminar este país?');">
            <input type="hidden" name="id" value="${pais.id}">
            <button type="submit">Eliminar</button>
        </form>
    </c:if>
</body>
</html>
