<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<fmt:setLocale value="es_EC"/>
<ui:pantalla titulo="Buscar en la API" icono="cloud-arrow-down" activa="buscar" ancho="buscar">

    <ui:formulario accion="/paises/buscar-api" metodo="get" progreso="Consultando…">
        <div class="fila-buscar">
            <ui:campo id="nombre" etiqueta="Nombre común (en inglés)" valor="${nombre}" requerido="true"
                      placeholder="Por ejemplo: Ecuador, Uruguay, Portugal" autocomplete="off"/>
            <ui:boton icono="magnifying-glass">Buscar</ui:boton>
        </div>
    </ui:formulario>

    <c:if test="${resultados != null}">
        <c:choose>
            <c:when test="${empty resultados}">
                <div class="estado" data-estado><ui:mensaje tipo="info" mensaje="No se encontraron países con ese nombre"/></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="p" items="${resultados}">
                    <div class="ficha capa">
                        <dl>
                            <dt>Nombre</dt><dd><c:out value="${p.nombre}"/></dd>
                            <dt>Capital</dt><dd><ui:dato valor="${p.capital}"/></dd>
                            <dt>Región</dt><dd><c:out value="${empty regiones[p.region] ? p.region : regiones[p.region]}"/></dd>
                            <dt>Población</dt><dd><fmt:formatNumber value="${p.poblacion}" groupingUsed="true"/></dd>
                            <dt>Moneda</dt><dd><ui:dato valor="${p.moneda}"/></dd>
                        </dl>
                        <ui:formulario accion="/paises/guardar" progreso="Guardando…" clase="centrado">
                            <input type="hidden" name="nombre" value="<c:out value='${p.nombre}'/>">
                            <input type="hidden" name="capital" value="<c:out value='${p.capital}'/>">
                            <input type="hidden" name="region" value="<c:out value='${p.region}'/>">
                            <input type="hidden" name="poblacion" value="<c:out value='${p.poblacion}'/>">
                            <input type="hidden" name="moneda" value="<c:out value='${p.moneda}'/>">
                            <ui:boton icono="floppy-disk">Guardar en la base de datos</ui:boton>
                        </ui:formulario>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </c:if>
</ui:pantalla>
