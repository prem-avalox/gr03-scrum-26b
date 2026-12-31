package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.service.IReporteService;
import ec.edu.epn.alerfire.service.ReporteServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controlador web para el registro de reportes de conato de incendio (HU-02 / T12).
 * Impide el registro cuando el ciudadano se encuentra suspendido por acumular 3 falsas alarmas.
 */
@WebServlet(name = "ReporteServlet", urlPatterns = {"/reportar"})
public class ReporteServlet extends HttpServlet {

    private static final String RUTA_REPORTAR = "/reportar";
    private static final String RUTA_INCENDIOS = "/incendios";
    private static final String VISTA_REPORTAR = "/WEB-INF/views/pages/reportar-incendio.jsp";
    private static final String MOTIVO_SUSPENSION =
            "Cuenta suspendida por acumular 3 falsas alarmas. No puede registrar nuevos reportes.";

    private final IReporteService reporteService;

    public ReporteServlet() {
        this(new ReporteServiceImpl());
    }

    public ReporteServlet(IReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Ciudadano ciudadano = validarCiudadano(req, resp);
        if (ciudadano == null) {
            return;
        }
        ciudadano = refrescarCiudadano(req.getSession(false), ciudadano);

        boolean suspendido = ciudadano.isSuspendido();
        req.setAttribute("ciudadano", ciudadano);
        req.setAttribute("suspendido", suspendido);
        req.setAttribute("cuentaSuspendida", suspendido);
        if (suspendido) {
            req.setAttribute("motivoSuspension", MOTIVO_SUSPENSION);
        }
        req.getRequestDispatcher(VISTA_REPORTAR).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Ciudadano ciudadano = validarCiudadano(req, resp);
        if (ciudadano == null) {
            return;
        }

        HttpSession session = req.getSession(false);
        ciudadano = refrescarCiudadano(session, ciudadano);

        if (ciudadano.isSuspendido()) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            redirigirConError(req, resp, session,
                    "Registro bloqueado: su cuenta se encuentra suspendida por acumular 3 falsas alarmas.");
            return;
        }

        String descripcion = req.getParameter("descripcion");
        if (descripcion == null || descripcion.trim().isEmpty()) {
            redirigirConError(req, resp, session, "Debe ingresar la descripción del conato de incendio.");
            return;
        }

        if (reporteService == null) {
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Servicio de registro de reportes aún no configurado.");
            return;
        }

        try {
            Ubicacion ubicacion = construirUbicacion(req);
            Incendio creado = reporteService.registrarReporte(ciudadano, descripcion.trim(), ubicacion);
            if (creado == null) {
                redirigirConError(req, resp, session, "No se pudo registrar el reporte.");
                return;
            }
            session.setAttribute("mensajeExito", "Reporte #" + creado.getId() + " registrado correctamente.");
            resp.sendRedirect(req.getContextPath() + RUTA_INCENDIOS);
        } catch (IllegalStateException ex) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            redirigirConError(req, resp, session, ex.getMessage());
        }
    }

    private Ciudadano refrescarCiudadano(HttpSession session, Ciudadano ciudadano) {
        if (reporteService == null) {
            return ciudadano;
        }
        Ciudadano actualizado = reporteService.obtenerCiudadanoActualizado(ciudadano);
        if (actualizado != null && session != null) {
            session.setAttribute("usuario", actualizado);
            return actualizado;
        }
        return ciudadano;
    }

    private Ciudadano validarCiudadano(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Object usuario = session != null ? session.getAttribute("usuario") : null;
        if (!(usuario instanceof Ciudadano)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Acceso denegado: se requiere iniciar sesión como ciudadano.");
            return null;
        }
        return (Ciudadano) usuario;
    }

    private Ubicacion construirUbicacion(HttpServletRequest req) {
        double lat = parsearCoordenada(req.getParameter("latitud"), -0.1807);
        double lng = parsearCoordenada(req.getParameter("longitud"), -78.4678);
        String direccion = req.getParameter("direccion");
        String dirLimpia = (direccion != null && !direccion.trim().isEmpty())
                ? direccion.trim()
                : "Ubicación reportada";
        return new Ubicacion(lat, lng, dirLimpia);
    }

    private double parsearCoordenada(String valor, double valorPorDefecto) {
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException ex) {
            return valorPorDefecto;
        }
    }

    private void redirigirConError(HttpServletRequest req, HttpServletResponse resp,
                                   HttpSession session, String mensaje) throws IOException {
        session.setAttribute("mensajeError", mensaje);
        resp.sendRedirect(req.getContextPath() + RUTA_REPORTAR);
    }
}
