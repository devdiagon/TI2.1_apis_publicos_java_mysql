<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" trimDirectiveWhitespaces="true"
    description="Estructura de página: barra de navegación, hoja con cinta de título, mensaje de una sola vez y pie" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="titulo" required="true" description="Título de la cinta y de la pestaña" %>
<%@ attribute name="icono" required="false" description="Ícono Phosphor (sin el prefijo ph-) de la cinta" %>
<%@ attribute name="activa" required="false" description="Elemento activo de la navegación: paises, buscar o reportes" %>
<%@ attribute name="ancho" required="false" description="Ancho de la hoja: paises, form, buscar o reportes" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Mensaje dejado por el controlador en la sesión: se muestra una sola vez --%>
<c:set var="flashMensaje" value="${sessionScope.mensaje}"/>
<c:set var="flashTipo" value="${sessionScope.tipo}"/>
<c:remove var="mensaje" scope="session"/>
<c:remove var="tipo" scope="session"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titulo}"/> · APIs públicas Java</title>
    <link rel="stylesheet" href="https://unpkg.com/@phosphor-icons/web@2.1.1/src/regular/style.css">
    <link rel="stylesheet" href="https://unpkg.com/@phosphor-icons/web@2.1.1/src/duotone/style.css">
    <link rel="stylesheet" href="${ctx}/recursos/estilos.css">
</head>
<body>
<header class="barra-app">
    <div class="marca"><span class="insignia"><i class="ph-duotone ph-globe-hemisphere-west"></i></span>APIs públicas Java MySQL</div>
    <nav aria-label="Principal">
        <a class="nav-btn${activa == 'paises' ? ' activa' : ''}" href="${ctx}/paises"${activa == 'paises' ? ' aria-current="page"' : ''}><i class="ph ph-house"></i><span>Inicio</span></a>
        <a class="nav-btn${activa == 'buscar' ? ' activa' : ''}" href="${ctx}/paises/buscar-api"${activa == 'buscar' ? ' aria-current="page"' : ''}><i class="ph ph-cloud-arrow-down"></i><span>Buscar en la API</span></a>
        <a class="nav-btn${activa == 'reportes' ? ' activa' : ''}" href="${ctx}/reportes"${activa == 'reportes' ? ' aria-current="page"' : ''}><i class="ph ph-chart-bar"></i><span>Reportes</span></a>
    </nav>
</header>

<main class="pagina pagina--${empty ancho ? 'form' : ancho}">
    <section class="hoja">
        <div class="cinta">
            <span class="insignia"><i class="ph-duotone ph-${empty icono ? 'squares-four' : icono}"></i></span>
            <h1><c:out value="${titulo}"/></h1>
        </div>
        <jsp:doBody/>
        <c:if test="${not empty flashMensaje}">
            <div class="estado" data-estado><ui:mensaje tipo="${flashTipo}" mensaje="${flashMensaje}"/></div>
        </c:if>
    </section>
</main>

<footer class="pie">
    <span>Arquitectura de Software - 36883</span>
    <span>Frederick Tipán</span>
</footer>
<script src="${ctx}/recursos/app.js"></script>
</body>
</html>
