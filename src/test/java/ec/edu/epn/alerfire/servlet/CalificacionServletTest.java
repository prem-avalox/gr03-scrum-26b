package ec.edu.epn.alerfire.servlet;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.EstadoIncendio;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.service.ICalificacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias TDD para CalificacionServlet (HU-01 / HU-02).
 */
@ExtendWith(MockitoExtension.class)
class CalificacionServletTest {

    @Mock
    private ICalificacionService calificacionService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    private CalificacionServlet servlet;
    private Bombero bombero;
    private Ciudadano ciudadano;

    @BeforeEach
    void setUp() {
        servlet = new CalificacionServlet(calificacionService);
        bombero = new Bombero("Cap. Torres", "torres@epn.edu.ec", "hash", "Capitán", "Estación 1");
        ciudadano = new Ciudadano("Ana Pérez", "ana@epn.edu.ec", "hash", "0991112222");
    }

    @Test
    void rechazaDoGetCuandoUsuarioNoTieneSesion() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verifyNoInteractions(calificacionService);
    }

    @Test
    void rechazaDoPostCuandoUsuarioNoTieneRolBombero() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(ciudadano);

        servlet.doPost(request, response);

        verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN), contains("bombero"));
        verifyNoInteractions(calificacionService);
    }

    @Test
    void bonificaMas50CuandoBomberoConfirmaReporteEnAtencion() throws Exception {
        Incendio reporte = new Incendio("Humo en quebrada", new Ubicacion(-0.18, -78.47, "Quito"), ciudadano);
        reporte.setId(10L);
        reporte.setEstado(EstadoIncendio.EN_PROCESO_DE_ATENCION);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("10");
        when(request.getParameter("accion")).thenReturn("calificar_veraz");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(10L)).thenReturn(reporte);
        when(calificacionService.confirmarVeracidad(reporte, bombero)).thenReturn(150);

        servlet.doPost(request, response);

        verify(calificacionService).confirmarVeracidad(reporte, bombero);
        verify(session).setAttribute(eq("mensajeExito"), contains("+50"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void rechazaVeracidadEnServidorCuandoEstadoSigueEnReportado() throws Exception {
        Incendio reporteInicial = new Incendio("Humo reciente", new Ubicacion(-0.18, -78.47, "Quito"), ciudadano);
        reporteInicial.setId(12L);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("12");
        when(request.getParameter("accion")).thenReturn("calificar_veraz");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(12L)).thenReturn(reporteInicial);

        servlet.doPost(request, response);

        verify(calificacionService, never()).confirmarVeracidad(any(), any());
        verify(session).setAttribute(eq("mensajeError"), contains("En Proceso de Atención"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void capturaIllegalStateExceptionYRedirigeConMensajeError() throws Exception {
        Incendio reporte = new Incendio("Humo en quebrada", new Ubicacion(-0.18, -78.47, "Quito"), ciudadano);
        reporte.setId(13L);
        reporte.setEstado(EstadoIncendio.EN_PROCESO_DE_ATENCION);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("13");
        when(request.getParameter("accion")).thenReturn("calificar_veraz");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(13L)).thenReturn(reporte);
        when(calificacionService.confirmarVeracidad(reporte, bombero))
                .thenThrow(new IllegalStateException("El ciudadano se encuentra suspendido preventivamente."));

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("mensajeError"), contains("suspendido"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void sancionaFalsaAlarmaCuandoBomberoCalificaComoFalsa() throws Exception {
        Incendio reporte = new Incendio("Falsa alerta", new Ubicacion(-0.18, -78.47, "Quito"), ciudadano);
        reporte.setId(14L);
        reporte.setEstado(EstadoIncendio.EN_PROCESO_DE_ATENCION);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("14");
        when(request.getParameter("accion")).thenReturn("sancionar_falsa_alarma");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(14L)).thenReturn(reporte);
        when(calificacionService.sancionarFalsaAlarma(reporte, bombero)).thenReturn(0);

        servlet.doPost(request, response);

        verify(calificacionService).sancionarFalsaAlarma(reporte, bombero);
        verify(session).setAttribute(eq("mensajeExito"), contains("-100"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void conservaCalificacionYPuntajeCuandoReporteYaFueCalificado() throws Exception {
        Incendio yaCalificado = new Incendio("Conato ya revisado", new Ubicacion(-0.19, -78.48, "Norte"), ciudadano);
        yaCalificado.setId(11L);
        yaCalificado.setCalificadoVeraz(true);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("11");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(11L)).thenReturn(yaCalificado);

        servlet.doPost(request, response);

        verify(calificacionService, never()).confirmarVeracidad(any(), any());
        verify(session).setAttribute(eq("mensajeError"), contains("ya fue calificado"));
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void rechazaCuandoIdIncendioEsInvalidoONoExiste() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn(null);
        when(request.getParameter("idIncendio")).thenReturn("abc");
        when(request.getContextPath()).thenReturn("");

        servlet.doPost(request, response);

        verify(calificacionService, never()).confirmarVeracidad(any(), any());
        verify(session).setAttribute(eq("mensajeError"), anyString());
        verify(response).sendRedirect("/incendios");
    }

    @Test
    void permiteDoGetCuandoUsuarioEsBombero() throws Exception {
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(calificacionService.listarIncendios()).thenReturn(List.of());
        when(request.getRequestDispatcher("/WEB-INF/views/pages/incendios.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("incendios", List.of());
        verify(request).setAttribute("bombero", bombero);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void rechazaCuandoReporteNoExiste() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("usuario")).thenReturn(bombero);
        when(request.getParameter("incendioId")).thenReturn("99");
        when(request.getContextPath()).thenReturn("");
        when(calificacionService.buscarIncendioPorId(99L)).thenReturn(null);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("mensajeError"), contains("no existe"));
        verify(response).sendRedirect("/incendios");
    }
}
