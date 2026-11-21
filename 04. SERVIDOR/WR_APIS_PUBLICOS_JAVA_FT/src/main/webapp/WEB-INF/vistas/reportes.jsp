<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<fmt:setLocale value="es_EC"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Reportes" icono="chart-bar" activa="reportes" ancho="reportes">

    <c:choose>
        <c:when test="${empty conteo}">
            <ui:mensaje tipo="info" mensaje="Aún no hay países; importe primero desde Inicio"/>
        </c:when>
        <c:otherwise>
            <div class="reporte-fila">
                <div class="tabla-wrap" style="max-height:none">
                    <table>
                        <thead><tr><th>Región</th><th class="num">Países</th><th style="width:40%"></th></tr></thead>
                        <tbody>
                            <c:forEach var="e" items="${conteo}">
                                <tr>
                                    <td><c:out value="${e.key}"/></td>
                                    <td class="num"><c:out value="${e.value}"/></td>
                                    <td><div class="pista"><div class="barra-rel" style="width:${e.value * 100 / regionTopTotal}%"></div></div></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="globo-tarjeta capa">
                    <img src="${ctx}/recursos/globo.gif" alt="Globo terráqueo girando">
                </div>
            </div>

            <div class="datos">
                <div class="dato capa">
                    <span class="insignia"><i class="ph-duotone ph-map-trifold"></i></span>
                    <div><small>Región con más países</small><b><c:out value="${regionTop}"/> · <c:out value="${regionTopTotal}"/></b></div>
                </div>
                <div class="dato capa">
                    <span class="insignia"><i class="ph-duotone ph-users-three"></i></span>
                    <div><small>País más poblado</small>
                        <b><c:out value="${masPoblado.nombre}"/> · <fmt:formatNumber value="${masPoblado.poblacion}" groupingUsed="true"/> hab.</b></div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</ui:pantalla>
