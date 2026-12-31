package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.EstadoIncendio;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.service.CalificacionServiceImpl;
import ec.edu.epn.alerfire.service.ICalificacionService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Controlador web para la calificación de veracidad o falsa alarma de reportes ciudadanos (HU-01 / HU-02).
 * Restringe el acceso exclusivamente a usuarios autenticados con rol {@link Bombero}.
 */
@WebServlet(name = "CalificacionServlet", urlPatterns = {"/calificar", "/reputacion"})
public class CalificacionServlet extends HttpServlet {

    private static final String RUTA_LISTADO_INCENDIOS = "/incendios";
    private static final String VISTA_CALIFICAR = "/WEB-INF/views/pages/incendios.jsp";

    private final ICalificacionService calificacionService;

    public CalificacionServlet() {
        this(new CalificacionServiceImpl());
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
        if (calificacionService != null) {
            List<Incendio> incendios = calificacionService.listarIncendios();
            req.setAttribute("incendios", incendios);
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
        Long idIncendio = obtenerIdIncendio(req);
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
        try {
            if ("veridico".equalsIgnoreCase(accion) || "calificar_veraz".equalsIgnoreCase(accion)) {
                procesarVeracidad(req, resp, session, bombero, incendio);
                return;
            }
            if ("sancionar_falsa_alarma".equalsIgnoreCase(accion)) {
                procesarFalsaAlarma(req, resp, session, bombero, incendio);
                return;
            }
            redirigirConError(req, resp, session, "Acción de calificación no reconocida.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirigirConError(req, resp, session, ex.getMessage());
        }
    }

    private void procesarVeracidad(HttpServletRequest req, HttpServletResponse resp,
                                   HttpSession session, Bombero bombero, Incendio incendio) throws IOException {
        if (!esEstadoAptoVeraz(incendio.getEstado())) {
            redirigirConError(req, resp, session,
                    "Operación denegada: el reporte #" + incendio.getId()
                            + " debe estar En Proceso de Atención, Bajo Control o Extinto para confirmar veracidad.");
            return;
        }
        if (incendio.getCiudadano() != null && incendio.getCiudadano().isSuspendido()) {
            redirigirConError(req, resp, session,
                    "Operación denegada: no se puede bonificar a un ciudadano con cuenta suspendida.");
            return;
        }
        int nuevoPuntaje = calificacionService.confirmarVeracidad(incendio, bombero);
        session.setAttribute("mensajeExito",
                "Reporte #" + incendio.getId() + " confirmado como verídico (+50 pts). Nuevo puntaje: " + nuevoPuntaje + ".");
        resp.sendRedirect(req.getContextPath() + RUTA_LISTADO_INCENDIOS);
    }

    private void procesarFalsaAlarma(HttpServletRequest req, HttpServletResponse resp,
                                     HttpSession session, Bombero bombero, Incendio incendio) throws IOException {
        EstadoIncendio estado = incendio.getEstado();
        if (estado == EstadoIncendio.FALSA_ALARMA || estado == EstadoIncendio.EXTINTO) {
            redirigirConError(req, resp, session,
                    "Operación denegada: el estado actual del reporte #" + incendio.getId()
                            + " no permite sancionarlo como falsa alarma.");
            return;
        }
        int nuevoPuntaje = calificacionService.sancionarFalsaAlarma(incendio, bombero);
        session.setAttribute("mensajeExito",
                "Reporte #" + incendio.getId() + " sancionado como falsa alarma (-100 pts). Nuevo puntaje: " + nuevoPuntaje + ".");
        resp.sendRedirect(req.getContextPath() + RUTA_LISTADO_INCENDIOS);
    }

    private boolean esEstadoAptoVeraz(EstadoIncendio estado) {
        return estado == EstadoIncendio.EN_PROCESO_DE_ATENCION
                || estado == EstadoIncendio.BAJO_CONTROL
                || estado == EstadoIncendio.EXTINTO;
    }

    private Long obtenerIdIncendio(HttpServletRequest req) {
        String paramId = req.getParameter("incendioId");
        if (paramId == null || paramId.trim().isEmpty()) {
            paramId = req.getParameter("idIncendio");
        }
        return parsearId(paramId);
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
