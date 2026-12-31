<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
    Vista principal de /incendios (HU-01 / T06).
    Contrato esperado desde IncendioServlet / ReputacionServlet:
      - requestScope.incendios : List<Incendio>
      - sessionScope.usuario   : Usuario (Bombero o Ciudadano)
      - sessionScope.rol       : "BOMBERO" | "CIUDADANO" (opcional si usuario ya es instancia de Bombero)
      - mensajeExito / mensajeError en requestScope o sessionScope (opcional)
--%>
<c:set var="afRolSesion" value="${not empty sessionScope.rol ? sessionScope.rol : requestScope.rol}"/>
<c:set var="esBombero"
       value="${afRolSesion eq 'BOMBERO'
                or afRolSesion eq 'Bombero'
                or (not empty sessionScope.usuario and sessionScope.usuario['class'].simpleName eq 'Bombero')
                or requestScope.esBombero eq true}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Conatos de Incendio &mdash; AlerFire 2.0</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tokens.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/organisms/navbar.jspf" %>

<main class="af-main">
    <section class="af-page-header">
        <div>
            <h1 class="af-page-header__title">Conatos de Incendio</h1>
            <p class="af-page-header__subtitle">
                <c:choose>
                    <c:when test="${esBombero}">
                        Panel de Bombero: confirma veracidad (+50 pts) o sanciona falsas alarmas (-100 pts) para gestionar la confiabilidad ciudadana.
                    </c:when>
                    <c:otherwise>
                        Seguimiento comunitario de conatos reportados y niveles de confiabilidad ciudadana.
                    </c:otherwise>
                </c:choose>
            </p>
        </div>
        <div class="af-legend" aria-label="Tramos de confiabilidad">
            <span class="af-badge af-badge--bronce">BRONCE &lt; 100 pts</span>
            <span class="af-badge af-badge--plata">PLATA 100-299 pts</span>
            <span class="af-badge af-badge--oro">ORO &ge; 300 pts</span>
        </div>
    </section>

    <%@ include file="/WEB-INF/jspf/molecules/alert-feedback.jspf" %>

    <section class="af-incendios-list" aria-label="Listado de conatos de incendio">
        <c:choose>
            <c:when test="${empty incendios}">
                <div class="af-card af-empty-state">
                    <h2>No hay conatos registrados</h2>
                    <p>Cuando los ciudadanos envíen reportes de incendio aparecerán en este panel.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="incendio" items="${incendios}">
                    <%@ include file="/WEB-INF/jspf/molecules/incendio-card.jspf" %>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/jspf/organisms/footer.jspf" %>
</body>
</html>
