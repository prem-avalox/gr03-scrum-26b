<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    Vista principal de /reportar (HU-02 / T13).
    Contrato esperado desde ReportarServlet:
      - requestScope.ciudadano (opcional) o sessionScope.usuario (instancia de Ciudadano)
      - requestScope.suspendido / sessionScope.suspendido (Boolean opcional)
      - mensajeExito / mensajeError en requestScope o sessionScope (opcional)
    Criterio HU-02:
      Si ciudadano.suspendido == true, muestra exactamente el aviso
      "Emisión de Reportes Bloqueada Temporalmente" junto al botón deshabilitado
      "Reporte Inhabilitado por Suspensión".
--%>
<c:set var="ciudadanoAutenticado"
       value="${not empty requestScope.ciudadano
                ? requestScope.ciudadano
                : (not empty sessionScope.usuario and sessionScope.usuario['class'].simpleName eq 'Ciudadano'
                   ? sessionScope.usuario
                   : null)}"/>
<c:set var="ciudadano" value="${ciudadanoAutenticado}"/>
<c:set var="ciudadanoSuspendido"
       value="${(not empty ciudadanoAutenticado and ciudadanoAutenticado.suspendido)
                or requestScope.suspendido eq true
                or sessionScope.suspendido eq true}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reportar Incendio &mdash; AlerFire 2.0</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tokens.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/organisms/navbar.jspf" %>

<main class="af-main">
    <section class="af-page-header">
        <div>
            <h1 class="af-page-header__title">Reportar Conato de Incendio</h1>
            <p class="af-page-header__subtitle">
                Emite una alerta temprana para despachar atención de bomberos. Los reportes falsos restan 100 puntos y suspenden la cuenta a la 3.ª falta.
            </p>
        </div>
    </section>

    <%@ include file="/WEB-INF/jspf/molecules/alert-feedback.jspf" %>

    <c:if test="${not empty ciudadano}">
        <section class="af-card af-citizen-summary" aria-label="Estado de reputación del ciudadano">
            <div>
                <span class="af-incendio-card__citizen-label">Ciudadano autenticado:</span>
                <strong><c:out value="${ciudadano.nombre}"/></strong>
            </div>
            <%@ include file="/WEB-INF/jspf/atoms/badge-confiabilidad.jspf" %>
        </section>
    </c:if>

    <section class="af-card af-report-section">
        <%@ include file="/WEB-INF/jspf/molecules/aviso-suspension.jspf" %>
        <%@ include file="/WEB-INF/jspf/molecules/form-reportar-incendio.jspf" %>
    </section>
</main>

<%@ include file="/WEB-INF/jspf/organisms/footer.jspf" %>
</body>
</html>
