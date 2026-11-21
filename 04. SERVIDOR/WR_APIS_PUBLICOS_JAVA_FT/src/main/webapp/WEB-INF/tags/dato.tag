<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true"
    description="Muestra un dato de texto escapado, o un guion si falta" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="valor" required="false" type="java.lang.Object" %>
<c:choose>
    <c:when test="${empty valor}"><span class="sin-dato">—</span></c:when>
    <c:otherwise><c:out value="${valor}"/></c:otherwise>
</c:choose>
