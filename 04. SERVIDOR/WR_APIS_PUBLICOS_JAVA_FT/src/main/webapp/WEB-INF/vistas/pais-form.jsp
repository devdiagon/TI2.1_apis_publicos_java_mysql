<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="editando" value="${pais.id > 0}"/>
<ui:pantalla titulo="${editando ? 'Editar país' : 'Nuevo país'}" icono="pencil-simple-line" activa="paises" ancho="form">

    <ui:formulario accion="/paises/guardar" progreso="Guardando…">
        <c:if test="${editando}"><input type="hidden" name="id" value="${pais.id}"></c:if>
        <ui:campo id="nombre" etiqueta="Nombre" valor="${pais.nombre}" maxlength="100"/>
        <ui:campo id="capital" etiqueta="Capital" valor="${pais.capital}" maxlength="100"/>
        <ui:selector id="region" etiqueta="Región" opciones="${regiones}" seleccionada="${pais.region}" vacio="Seleccione…" conservar="true"/>
        <ui:campo id="poblacion" etiqueta="Población" inputmode="numeric" soloNumeros="true" placeholder="Solo dígitos"
                  valor="${pais.poblacion >= 0 and (editando or pais.nombre != null) ? pais.poblacion : ''}"/>
        <ui:campo id="moneda" etiqueta="Moneda" valor="${pais.moneda}" maxlength="100"/>
        <div class="fila-botones">
            <ui:boton icono="floppy-disk">Guardar</ui:boton>
            <ui:boton tipo="secundario" href="/paises" icono="x">Cancelar</ui:boton>
        </div>
    </ui:formulario>

    <c:if test="${editando}">
        <ui:formulario accion="/paises/eliminar" confirmar="¿Eliminar este país?" progreso="Eliminando…">
            <input type="hidden" name="id" value="${pais.id}">
            <ui:boton tipo="secundario" icono="trash" completo="true" salida="true">Eliminar</ui:boton>
        </ui:formulario>
    </c:if>
</ui:pantalla>
