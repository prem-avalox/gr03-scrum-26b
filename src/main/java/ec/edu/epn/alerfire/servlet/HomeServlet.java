package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.dao.UsuarioDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Punto de entrada web inicial de AlerFire Release 2.0.
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO;

    public HomeServlet() {
        this(new UsuarioDAO());
    }

    public HomeServlet(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("bomberoDemo", usuarioDAO.buscarPrimerBombero());
        req.setAttribute("ciudadanosDemo", usuarioDAO.listarCiudadanos());
        req.getRequestDispatcher("/WEB-INF/views/pages/home.jsp").forward(req, resp);
    }
}
