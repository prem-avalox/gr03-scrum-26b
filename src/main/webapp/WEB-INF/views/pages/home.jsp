<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AlerFire Release 2.0</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tokens.css">
</head>
<body>
<%@ include file="/WEB-INF/jspf/organisms/navbar.jspf" %>
<main class="af-main">
    <%@ include file="/WEB-INF/jspf/molecules/alert-feedback.jspf" %>

    <section class="af-card">
        <h1>AlerFire &mdash; Alerta Temprana de Incendios</h1>
        <p>Selecciona un rol de prueba para validar la gobernanza de reputación ciudadana (HU-01 y HU-02):</p>

        <div class="af-actions" style="display:flex; flex-wrap:wrap; gap:0.75rem; margin-top:1rem;">
            <c:if test="${not empty bomberoDemo}">
                <form action="${pageContext.request.contextPath}/sesion" method="post">
                    <input type="hidden" name="rol" value="BOMBERO"/>
                    <button type="submit" class="af-btn af-btn--veraz">
                        Entrar como Bombero (<c:out value="${bomberoDemo.nombre}"/>)
                    </button>
                </form>
            </c:if>

            <c:forEach var="ciudadano" items="${ciudadanosDemo}">
                <form action="${pageContext.request.contextPath}/sesion" method="post">
                    <input type="hidden" name="rol" value="CIUDADANO"/>
                    <input type="hidden" name="usuarioId" value="${ciudadano.id}"/>
                    <input type="hidden" name="destino" value="/reportar"/>
                    <button type="submit" class="af-btn af-btn--primary">
                        Entrar como Ciudadano: <c:out value="${ciudadano.nombre}"/>
                        (<c:out value="${ciudadano.puntosReputacion}"/> pts &middot; <c:out value="${ciudadano.reportesFalsos}"/>/3 faltas)
                    </button>
                </form>
            </c:forEach>

            <c:if test="${not empty sessionScope.usuario}">
                <form action="${pageContext.request.contextPath}/sesion" method="post">
                    <input type="hidden" name="accion" value="cerrar"/>
                    <button type="submit" class="af-btn af-btn--falsa">Cerrar sesión</button>
                </form>
            </c:if>
        </div>
    </section>
</main>
<%@ include file="/WEB-INF/jspf/organisms/footer.jspf" %>
</body>
</html>
