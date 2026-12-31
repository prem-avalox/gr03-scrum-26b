package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.dao.UsuarioDAO;
import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Ciudadano;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Controlador web para iniciar o cambiar la sesión de prueba entre Bombero y Ciudadano.
 */
@WebServlet(name = "SesionServlet", urlPatterns = {"/sesion"})
public class SesionServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO;

    public SesionServlet() {
        this(new UsuarioDAO());
    }

    public SesionServlet(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        if ("cerrar".equalsIgnoreCase(accion)) {
            HttpSession existing = req.getSession(false);
            if (existing != null) {
                existing.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        HttpSession session = req.getSession(true);
        String rol = req.getParameter("rol");

        if ("BOMBERO".equalsIgnoreCase(rol)) {
            Bombero bombero = usuarioDAO.buscarPrimerBombero();
            if (bombero == null) {
                session.setAttribute("mensajeError", "No hay un usuario bombero registrado.");
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }
            session.setAttribute("usuario", bombero);
            session.setAttribute("rol", "BOMBERO");
            session.setAttribute("mensajeExito", "Sesión iniciada como Bombero: " + bombero.getNombre());
            resp.sendRedirect(req.getContextPath() + "/incendios");
            return;
        }

        if ("CIUDADANO".equalsIgnoreCase(rol)) {
            Ciudadano ciudadano = resolverCiudadano(req.getParameter("usuarioId"));
            if (ciudadano == null) {
                session.setAttribute("mensajeError", "No hay un ciudadano registrado.");
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }
            session.setAttribute("usuario", ciudadano);
            session.setAttribute("rol", "CIUDADANO");
            session.setAttribute("mensajeExito", "Sesión iniciada como Ciudadano: " + ciudadano.getNombre());
            String destino = "/reportar".equals(req.getParameter("destino")) ? "/reportar" : "/incendios";
            resp.sendRedirect(req.getContextPath() + destino);
            return;
        }

        session.setAttribute("mensajeError", "Rol de sesión no válido.");
        resp.sendRedirect(req.getContextPath() + "/home");
    }

    private Ciudadano resolverCiudadano(String usuarioIdParam) {
        if (usuarioIdParam != null && !usuarioIdParam.trim().isEmpty()) {
            try {
                Long id = Long.parseLong(usuarioIdParam.trim());
                Ciudadano encontrado = usuarioDAO.buscarCiudadanoPorId(id);
                if (encontrado != null) {
                    return encontrado;
                }
            } catch (NumberFormatException ignored) {
                // Usa el primer ciudadano disponible si el parámetro no es numérico
            }
        }
        List<Ciudadano> ciudadanos = usuarioDAO.listarCiudadanos();
        return ciudadanos.isEmpty() ? null : ciudadanos.get(0);
    }
}
