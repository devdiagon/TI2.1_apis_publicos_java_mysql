<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true"
    description="Etiqueta + campo de texto" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="nombre" required="false" description="Nombre del parámetro (por defecto, el id)" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="valor" required="false" type="java.lang.Object" %>
<%@ attribute name="tipo" required="false" description="text (por defecto), search, etc." %>
<%@ attribute name="placeholder" required="false" %>
<%@ attribute name="maxlength" required="false" %>
<%@ attribute name="inputmode" required="false" %>
<%@ attribute name="autocomplete" required="false" %>
<%@ attribute name="requerido" required="false" type="java.lang.Boolean" %>
<%@ attribute name="soloNumeros" required="false" type="java.lang.Boolean" description="Solo acepta dígitos (app.js descarta lo demás al escribir o pegar)" %>
<div class="bloque">
    <label class="etiqueta" for="<c:out value='${id}'/>"><c:out value="${etiqueta}"/></label>
    <input class="campo" id="<c:out value='${id}'/>" name="<c:out value='${empty nombre ? id : nombre}'/>" type="${empty tipo ? 'text' : tipo}"
           value="<c:out value='${valor}'/>"
           <c:if test="${not empty placeholder}">placeholder="<c:out value='${placeholder}'/>"</c:if>
           <c:if test="${not empty maxlength}">maxlength="<c:out value='${maxlength}'/>"</c:if>
           <c:if test="${not empty inputmode}">inputmode="<c:out value='${inputmode}'/>"</c:if>
           <c:if test="${not empty autocomplete}">autocomplete="<c:out value='${autocomplete}'/>"</c:if>
           <c:if test="${soloNumeros}">data-solo-numeros pattern="[0-9]*" title="Solo dígitos"</c:if>
           <c:if test="${requerido}">required</c:if>>
</div>
