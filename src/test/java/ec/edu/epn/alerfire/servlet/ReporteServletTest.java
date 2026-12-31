package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.service.IReporteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias TDD para ReporteServlet (HU-02 / T12).
 */
@ExtendWith(MockitoExtension.class)
class ReporteServletTest {

    @Mock
    private IReporteService reporteService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private ReporteServlet servlet;
    private Ciudadano ciudadanoActivo;
    private Ciudadano ciudadanoSuspendido;

    @BeforeEach
    void setUp() {
        servlet = new ReporteServlet(reporteService);
        ciudadanoActivo = new Ciudadano("Luis Mena", "luis@epn.edu.ec", "hash", "0991112233");

        ciudadanoSuspendido = new Ciudadano("Pedro Reincidente", "pedro@epn.edu.ec", "hash", "0984445566");
        ciudadanoSuspendido.setReportesFalsos(3);
        ciudadanoSuspendido.setPuntosReputacion(0);
        ciudadanoSuspendido.setSuspendido(true);
    }

    @Test
    void impideRegistroYMostrarMotivoCuandoCiudadanoEstaSuspendido() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(ciudadanoSuspendido);
        when(reporteService.obtenerCiudadanoActualizado(ciudadanoSuspendido)).thenReturn(ciudadanoSuspendido);
        when(request.getContextPath()).thenReturn("");

        servlet.doPost(request, response);

        verify(reporteService, never()).registrarReporte(any(), anyString(), any());
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(session).setAttribute(eq("mensajeError"), contains("suspendida"));
        verify(response).sendRedirect("/reportar");
    }

    @Test
    void muestraEstadoSuspendidoEnDoGetParaCiudadanoConTresFaltas() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(ciudadanoSuspendido);
        when(reporteService.obtenerCiudadanoActualizado(ciudadanoSuspendido)).thenReturn(ciudadanoSuspendido);
        when(request.getRequestDispatcher("/WEB-INF/views/pages/reportar-incendio.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("ciudadano", ciudadanoSuspendido);
        verify(request).setAttribute("suspendido", true);
        verify(request).setAttribute("cuentaSuspendida", true);
        verify(request).setAttribute(eq("motivoSuspension"), contains("3 falsas alarmas"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    void registraReporteCuandoCiudadanoEstaActivoYDatosSonValidos() throws Exception {
        Incendio creado = new Incendio("Humo denso", new Ubicacion(-0.18, -78.47, "La Floresta"), ciudadanoActivo);
        creado.setId(7L);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(ciudadanoActivo);
        when(reporteService.obtenerCiudadanoActualizado(ciudadanoActivo)).thenReturn(ciudadanoActivo);
        when(request.getParameter("descripcion")).thenReturn("Humo denso en quebrada");
        when(request.getParameter("latitud")).thenReturn("-0.18");
        when(request.getParameter("longitud")).thenReturn("-78.47");
        when(request.getParameter("direccion")).thenReturn("La Floresta");
        when(request.getContextPath()).thenReturn("");
        when(reporteService.registrarReporte(eq(ciudadanoActivo), eq("Humo denso en quebrada"), any(Ubicacion.class)))
                .thenReturn(creado);

        servlet.doPost(request, response);

        verify(reporteService).registrarReporte(eq(ciudadanoActivo), eq("Humo denso en quebrada"), any(Ubicacion.class));
        verify(session).setAttribute(eq("mensajeExito"), contains("#7"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void rechazaCuandoUsuarioNoEsCiudadanoAutenticado() throws Exception {
        Bombero bombero = new Bombero("Cap. Ruiz", "ruiz@epn.edu.ec", "hash", "Capitán", "Norte");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);

        servlet.doPost(request, response);

        verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verifyNoInteractions(reporteService);
    }

    @Test
    void noRegistraCuandoDescripcionEstaVacia() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(ciudadanoActivo);
        when(reporteService.obtenerCiudadanoActualizado(ciudadanoActivo)).thenReturn(ciudadanoActivo);
        when(request.getParameter("descripcion")).thenReturn("   ");
        when(request.getContextPath()).thenReturn("");

        servlet.doPost(request, response);

        verify(reporteService, never()).registrarReporte(any(), anyString(), any());
        verify(session).setAttribute(eq("mensajeError"), contains("descripción"));
        verify(response).sendRedirect("/reportar");
    }
}
