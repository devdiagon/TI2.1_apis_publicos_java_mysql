<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" trimDirectiveWhitespaces="true"
    description="Botón primario o secundario; con href es un enlace, sin href envía el formulario" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="tipo" required="false" description="primario (por defecto) o secundario" %>
<%@ attribute name="href" required="false" description="Ruta dentro del contexto; si se indica, se dibuja un enlace" %>
<%@ attribute name="icono" required="false" description="Ícono Phosphor (sin el prefijo ph-)" %>
<%@ attribute name="completo" required="false" type="java.lang.Boolean" description="Ancho completo" %>
<%@ attribute name="salida" required="false" type="java.lang.Boolean" description="Separado 32 del bloque anterior" %>
<c:set var="clases" value="boton boton--${empty tipo ? 'primario' : tipo}${completo ? ' boton--completo' : ''}${salida ? ' salida' : ''}"/>
<c:choose>
    <c:when test="${not empty href}">
        <a class="${clases}" href="${pageContext.request.contextPath}${href}"><c:if test="${not empty icono}"><i class="ph ph-${icono}"></i></c:if><jsp:doBody/></a>
    </c:when>
    <c:otherwise>
        <button class="${clases}" type="submit"><c:if test="${not empty icono}"><i class="ph ph-${icono}"></i></c:if><jsp:doBody/></button>
    </c:otherwise>
</c:choose>
