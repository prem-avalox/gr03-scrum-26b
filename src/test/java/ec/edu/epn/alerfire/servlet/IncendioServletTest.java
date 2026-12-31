package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.dao.IncendioDAO;
import ec.edu.epn.alerfire.model.Incendio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncendioServletTest {

    @Mock
    private IncendioDAO incendioDAO;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private RequestDispatcher dispatcher;

    @Test
    void doGetCargaListadoDeIncendiosYReenviaAJsp() throws Exception {
        List<Incendio> lista = List.of(new Incendio());
        when(incendioDAO.listarTodos()).thenReturn(lista);
        when(request.getRequestDispatcher("/WEB-INF/views/pages/incendios.jsp")).thenReturn(dispatcher);

        new IncendioServlet(incendioDAO).doGet(request, response);

        verify(request).setAttribute("incendios", lista);
        verify(dispatcher).forward(request, response);
    }
}
