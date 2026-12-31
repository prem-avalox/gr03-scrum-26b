package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.dao.IncendioDAO;
import ec.edu.epn.alerfire.dao.UsuarioDAO;
import ec.edu.epn.alerfire.model.*;
import ec.edu.epn.alerfire.util.DataInitializer;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración en H2 para DataInitializer, IncendioDAO y CalificacionServiceImpl.
 */
class CalificacionIntegracionTest {

    private final IncendioDAO incendioDAO = new IncendioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CalificacionServiceImpl service = new CalificacionServiceImpl(incendioDAO, new GestorReputacion());

    @AfterEach
    void limpiar() {
        HibernateUtil.shutdown();
    }

    @Test
    void dataInitializerCargaDatosSemillaIdempotentesYServicioCalificaEnH2() {
        DataInitializer.inicializarDatos();
        DataInitializer.inicializarDatos();

        Bombero bombero = usuarioDAO.buscarPrimerBombero();
        assertNotNull(bombero);

        List<Incendio> incendios = service.listarIncendios();
        assertEquals(3, incendios.size());

        Incendio objetivo = incendios.stream()
                .filter(i -> i.getEstado() == EstadoIncendio.EN_PROCESO_DE_ATENCION
                        && i.getCiudadano().getReportesFalsos() == 0)
                .findFirst()
                .orElseThrow();

        int nuevoPuntaje = service.confirmarVeracidad(objetivo, bombero);
        assertEquals(150, nuevoPuntaje);

        Incendio recargado = service.buscarIncendioPorId(objetivo.getId());
        assertEquals(Boolean.TRUE, recargado.getCalificadoVeraz());
        assertEquals(150, recargado.getCiudadano().getPuntosReputacion());
    }

    @Test
    void sancionEnTerceraFaltaSuspendeCiudadanoEnH2() {
        DataInitializer.inicializarDatos();

        Bombero bombero = usuarioDAO.buscarPrimerBombero();
        Incendio reincidente = service.listarIncendios().stream()
                .filter(i -> i.getCiudadano().getReportesFalsos() == 2)
                .findFirst()
                .orElseThrow();

        int puntajeFinal = service.sancionarFalsaAlarma(reincidente, bombero);
        assertEquals(0, puntajeFinal);

        Ciudadano actualizado = usuarioDAO.buscarCiudadanoPorId(reincidente.getCiudadano().getId());
        assertEquals(3, actualizado.getReportesFalsos());
        assertTrue(actualizado.isSuspendido());
    }
}
