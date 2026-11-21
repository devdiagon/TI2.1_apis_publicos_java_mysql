<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true"
    description="Panel de mensaje con ícono; no se dibuja si el mensaje está vacío" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="tipo" required="false" description="error, exito o info (por defecto info)" %>
<%@ attribute name="mensaje" required="true" %>
<c:if test="${not empty mensaje}">
    <c:set var="t" value="${tipo == 'error' or tipo == 'exito' ? tipo : 'info'}"/>
    <div class="mensaje mensaje--${t}" role="${t == 'error' ? 'alert' : 'status'}">
        <i class="ph ph-${t == 'error' ? 'warning-circle' : (t == 'exito' ? 'check-circle' : 'info')}"></i>
        <span><c:out value="${mensaje}"/></span>
    </div>
</c:if>
