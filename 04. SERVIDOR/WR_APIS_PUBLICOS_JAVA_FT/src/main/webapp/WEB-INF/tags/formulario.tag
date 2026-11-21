<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" trimDirectiveWhitespaces="true"
    description="Formulario; app.js muestra el progreso y bloquea los botones al enviarlo" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="accion" required="true" description="Ruta dentro del contexto, por ejemplo /paises/guardar" %>
<%@ attribute name="metodo" required="false" description="post (por defecto) o get" %>
<%@ attribute name="clase" required="false" %>
<%@ attribute name="confirmar" required="false" description="Texto de confirmación del navegador antes de enviar" %>
<%@ attribute name="progreso" required="false" description="Texto del indicador de progreso al enviar" %>
<%@ attribute name="filtro" required="false" type="java.lang.Boolean" description="Filtro en vivo: se reenvía solo al cambiar un campo" %>
<form method="${empty metodo ? 'post' : metodo}" action="${pageContext.request.contextPath}${accion}"
      <c:if test="${not empty clase}">class="<c:out value='${clase}'/>"</c:if>
      <c:if test="${not empty confirmar}">data-confirmar="<c:out value='${confirmar}'/>"</c:if>
      <c:if test="${not empty progreso}">data-progreso="<c:out value='${progreso}'/>"</c:if>
      <c:if test="${filtro}">data-filtro</c:if>>
    <jsp:doBody/>
</form>
