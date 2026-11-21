<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<fmt:setLocale value="es_EC"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Países" icono="list-magnifying-glass" activa="paises" ancho="paises">

    <div class="pozo">
        <ui:formulario accion="/paises" metodo="get" filtro="true" clase="filtros">
            <ui:selector id="region" etiqueta="Región" opciones="${regiones}" seleccionada="${region}" vacio="Todas"/>
            <ui:campo id="texto" etiqueta="Nombre" tipo="search" valor="${texto}" placeholder="Escriba para filtrar…" autocomplete="off"/>
            <noscript><ui:boton icono="magnifying-glass">Buscar</ui:boton></noscript>
        </ui:formulario>
    </div>

    <div class="barra">
        <span class="contador" aria-live="polite"><i class="ph ph-globe-hemisphere-west"></i><c:out value="${paises.size()}"/> países</span>
        <span class="acciones">
            <c:if test="${not empty region or not empty texto}">
                <a class="enlace" href="${ctx}/paises">Limpiar filtros</a>
            </c:if>
            <ui:formulario accion="/paises/importar" progreso="Importando países…" clase="form-linea">
                <ui:boton tipo="secundario" icono="cloud-arrow-down">Importar países</ui:boton>
            </ui:formulario>
            <ui:boton href="/paises/nuevo" icono="plus-circle">Nuevo país</ui:boton>
        </span>
    </div>

    <div class="tabla-wrap">
        <table>
            <thead>
                <tr><th>Nombre</th><th>Capital</th><th>Región</th><th class="num">Población</th><th>Moneda</th></tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty paises}">
                        <tr><td class="vacio" colspan="5">
                            <c:choose>
                                <c:when test="${not empty region or not empty texto}">Ningún país coincide con la búsqueda.</c:when>
                                <c:otherwise>Aún no hay países; importe primero con «Importar países».</c:otherwise>
                            </c:choose>
                        </td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="p" items="${paises}">
                            <tr>
                                <td><a href="${ctx}/paises/${p.id}"><c:out value="${p.nombre}"/></a></td>
                                <td><ui:dato valor="${p.capital}"/></td>
                                <td><c:out value="${empty regiones[p.region] ? p.region : regiones[p.region]}"/></td>
                                <td class="num"><fmt:formatNumber value="${p.poblacion}" groupingUsed="true"/></td>
                                <td><ui:dato valor="${p.moneda}"/></td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</ui:pantalla>
