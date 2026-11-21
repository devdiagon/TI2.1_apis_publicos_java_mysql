<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Error</title></head>
<body>
    <h1>No se pudo completar la operación</h1>
    <p><c:out value="${mensajeError}"/></p>
    <p><a href="${pageContext.request.contextPath}/">Volver al menú</a></p>
</body>
</html>
