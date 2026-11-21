<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true"
    description="Etiqueta + selector desplegable a partir de un mapa valor → texto" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="nombre" required="false" description="Nombre del parámetro (por defecto, el id)" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="opciones" required="true" type="java.util.Map" description="Mapa valor → texto visible" %>
<%@ attribute name="seleccionada" required="false" %>
<%@ attribute name="vacio" required="false" description="Texto de la opción sin valor (Todas, Seleccione…)" %>
<%@ attribute name="conservar" required="false" type="java.lang.Boolean"
    description="Si el valor seleccionado no está en las opciones, lo agrega (p. ej. una región nueva de la API)" %>
<div class="bloque">
    <label class="etiqueta" for="<c:out value='${id}'/>"><c:out value="${etiqueta}"/></label>
    <select class="selector" id="<c:out value='${id}'/>" name="<c:out value='${empty nombre ? id : nombre}'/>">
        <option value=""><c:out value="${empty vacio ? 'Seleccione…' : vacio}"/></option>
        <c:forEach var="o" items="${opciones}">
            <option value="<c:out value='${o.key}'/>"${o.key == seleccionada ? ' selected' : ''}><c:out value="${o.value}"/></option>
        </c:forEach>
        <c:if test="${conservar and not empty seleccionada and empty opciones[seleccionada]}">
            <option value="<c:out value='${seleccionada}'/>" selected><c:out value="${seleccionada}"/></option>
        </c:if>
    </select>
</div>
