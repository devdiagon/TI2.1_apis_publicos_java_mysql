<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" isErrorPage="false" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:pantalla titulo="Error" icono="warning-circle" ancho="form">
    <ui:mensaje tipo="error" mensaje="${mensajeError}"/>
    <div class="fila-botones">
        <ui:boton href="/paises" icono="house">Volver al inicio</ui:boton>
    </div>
</ui:pantalla>
