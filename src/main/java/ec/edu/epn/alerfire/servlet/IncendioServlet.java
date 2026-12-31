package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.dao.IncendioDAO;
import ec.edu.epn.alerfire.model.Incendio;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controlador web que consulta los reportes en H2 y renderiza la vista de conatos (/incendios).
 */
@WebServlet(name = "IncendioServlet", urlPatterns = {"/incendios"})
public class IncendioServlet extends HttpServlet {

    private static final String VISTA_INCENDIOS = "/WEB-INF/views/pages/incendios.jsp";

    private final IncendioDAO incendioDAO;

    public IncendioServlet() {
        this(new IncendioDAO());
    }

    public IncendioServlet(IncendioDAO incendioDAO) {
        this.incendioDAO = incendioDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Incendio> incendios = incendioDAO.listarTodos();
        req.setAttribute("incendios", incendios);
        req.getRequestDispatcher(VISTA_INCENDIOS).forward(req, resp);
    }
}
