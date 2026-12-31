package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.service.ICalificacionService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controlador web para la calificación de veracidad de reportes ciudadanos (HU-01 / T05).
 * Restringe el acceso exclusivamente a usuarios autenticados con rol {@link Bombero}.
 */
@WebServlet(name = "CalificacionServlet", urlPatterns = {"/calificar", "/reputacion"})
public class CalificacionServlet extends HttpServlet {

    private static final String RUTA_LISTADO_INCENDIOS = "/incendios";
    private static final String VISTA_CALIFICAR = "/WEB-INF/views/pages/incendios.jsp";

    private ICalificacionService calificacionService;

    public CalificacionServlet() {
    }

    public CalificacionServlet(ICalificacionService calificacionService) {
        this.calificacionService = calificacionService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Bombero bombero = validarRolBombero(req, resp);
        if (bombero == null) {
            return;
        }
        req.setAttribute("bombero", bombero);
        req.getRequestDispatcher(VISTA_CALIFICAR).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Bombero bombero = validarRolBombero(req, resp);
        if (bombero == null) {
            return;
        }

        HttpSession session = req.getSession(false);
        String paramId = req.getParameter("incendioId");
        if (paramId == null || paramId.trim().isEmpty()) {
            paramId = req.getParameter("idIncendio");
        }
        Long idIncendio = parsearId(paramId);
        if (idIncendio == null) {
            redirigirConError(req, resp, session, "Identificador de reporte inválido.");
            return;
        }

        if (calificacionService == null) {
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Servicio de calificación aún no configurado.");
            return;
        }

        Incendio incendio = calificacionService.buscarIncendioPorId(idIncendio);
        if (incendio == null) {
            redirigirConError(req, resp, session, "El reporte #" + idIncendio + " no existe.");
            return;
        }

        if (incendio.estaCalificado()) {
            redirigirConError(req, resp, session,
                    "El reporte #" + idIncendio + " ya fue calificado; calificación y puntaje conservados.");
            return;
        }

        String accion = req.getParameter("accion");
        if ("veridico".equalsIgnoreCase(accion) || "calificar_veraz".equalsIgnoreCase(accion)) {
            int nuevoPuntaje = calificacionService.confirmarVeracidad(incendio, bombero);
            session.setAttribute("mensajeExito",
                    "Reporte #" + idIncendio + " confirmado como verídico (+50 pts). Nuevo puntaje: " + nuevoPuntaje + ".");
            resp.sendRedirect(req.getContextPath() + RUTA_LISTADO_INCENDIOS);
            return;
        }

        redirigirConError(req, resp, session, "Acción de calificación no reconocida.");
    }

    private Bombero validarRolBombero(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object usuario = session != null ? session.getAttribute("usuario") : null;
        if (!(usuario instanceof Bombero)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso denegado: se requiere rol de bombero para calificar reportes.");
            return null;
        }
        return (Bombero) usuario;
    }

    private Long parsearId(String idParam) {
        if (idParam == null || idParam.trim().isEmpty()) {
            return null;
        }
        try {
            long parsed = Long.parseLong(idParam.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void redirigirConError(HttpServletRequest req, HttpServletResponse resp,
                                   HttpSession session, String mensaje) throws IOException {
        session.setAttribute("mensajeError", mensaje);
        resp.sendRedirect(req.getContextPath() + RUTA_LISTADO_INCENDIOS);
    }
}
