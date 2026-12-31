package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.NivelConfiabilidad;
import ec.edu.epn.alerfire.model.Ubicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * HU-01 / T01: pruebas unitarias de la bonificación de +50 puntos,
 * del cálculo del nivel de confiabilidad y de la protección contra recalificación.
 */
@ExtendWith(MockitoExtension.class)
class GestorReputacionBonificacionTest {

    private static final boolean VERIDICO = true;
    private static final boolean FALSA_ALARMA = false;

    @Mock
    private ICiudadanoDAO ciudadanoDAO;

    @InjectMocks
    private GestorReputacion gestor;

    private Ciudadano ciudadano;

    @BeforeEach
    void prepararCiudadano() {
        ciudadano = new Ciudadano("Carlos Mendoza", "carlos@epn.edu.ec", "hash", "0991234567");
    }

    @Test
    @DisplayName("CA1: un reporte verídico suma 50 puntos al ciudadano")
    void reporteVeridicoSuma50Puntos() {
        int resultado = gestor.evaluarVeracidad(ciudadano, VERIDICO);

        assertEquals(150, resultado);
        assertEquals(150, ciudadano.getPuntosReputacion());
        assertEquals(NivelConfiabilidad.PLATA, ciudadano.getNivelConfiabilidad());
        verify(ciudadanoDAO, times(1)).actualizar(ciudadano);
    }

    @Test
    @DisplayName("Bonificación de +50 promueve de BRONCE a PLATA en 100 puntos")
    void bonificacionPromueveABronceAPlata() {
        ciudadano.setPuntosReputacion(50);
        ciudadano.setNivelConfiabilidad(NivelConfiabilidad.BRONCE);

        int resultado = gestor.evaluarVeracidad(ciudadano, VERIDICO);

        assertEquals(100, resultado);
        assertEquals(NivelConfiabilidad.PLATA, ciudadano.getNivelConfiabilidad());
    }

    @Test
    @DisplayName("Bonificación de +50 promueve de PLATA a ORO en 300 puntos")
    void bonificacionPromueveDePlataAOro() {
        ciudadano.setPuntosReputacion(250);
        ciudadano.setNivelConfiabilidad(NivelConfiabilidad.PLATA);

        int resultado = gestor.evaluarVeracidad(ciudadano, VERIDICO);

        assertEquals(300, resultado);
        assertEquals(NivelConfiabilidad.ORO, ciudadano.getNivelConfiabilidad());
    }

    @ParameterizedTest(name = "{0} puntos se clasifican como {1}")
    @CsvSource({
            "0, BRONCE",
            "50, BRONCE",
            "99, BRONCE",
            "100, PLATA",
            "200, PLATA",
            "299, PLATA",
            "300, ORO",
            "500, ORO"
    })
    @DisplayName("Clasificación de nivel de confiabilidad en valores frontera")
    void clasificaNivelConfiabilidadEnFronteras(int puntos, NivelConfiabilidad esperado) {
        NivelConfiabilidad resultado = gestor.clasificarNivelConfiabilidad(puntos);

        assertEquals(esperado, resultado);
        assertNotNull(resultado.getDescripcion());
        assertFalse(resultado.getDescripcion().isBlank());
    }

    @Test
    @DisplayName("CA1: calificarReporte marca como verídico, suma +50 y actualiza nivel")
    void calificarReporteMarcaVeridicoYBonifica() {
        ciudadano.setPuntosReputacion(250);
        Incendio incendio = crearIncendio(ciudadano);

        int resultado = gestor.calificarReporte(incendio, VERIDICO);

        assertEquals(300, resultado);
        assertEquals(Boolean.TRUE, incendio.getCalificadoVeraz());
        assertEquals(NivelConfiabilidad.ORO, ciudadano.getNivelConfiabilidad());
        verify(ciudadanoDAO, times(1)).actualizar(ciudadano);
    }

    @Test
    @DisplayName("CA2: reporte ya calificado conserva calificación y puntaje sin cambios")
    void reporteYaCalificadoConservaCalificacionYPuntaje() {
        Incendio incendio = crearIncendio(ciudadano);
        incendio.setCalificadoVeraz(Boolean.TRUE);
        ciudadano.setPuntosReputacion(150);

        int resultado = gestor.calificarReporte(incendio, FALSA_ALARMA);

        assertEquals(150, resultado);
        assertEquals(Boolean.TRUE, incendio.getCalificadoVeraz());
        assertEquals(150, ciudadano.getPuntosReputacion());
        assertEquals(0, ciudadano.getReportesFalsos());
        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Ciudadano nulo lanza IllegalArgumentException y no llama al DAO")
    void ciudadanoNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> gestor.evaluarVeracidad(null, VERIDICO));

        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Ciudadano suspendido lanza IllegalStateException sin cambiar puntaje")
    void ciudadanoSuspendidoNoSeBonifica() {
        ciudadano.setSuspendido(true);

        assertThrows(IllegalStateException.class,
                () -> gestor.evaluarVeracidad(ciudadano, VERIDICO));

        assertEquals(100, ciudadano.getPuntosReputacion());
        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Si el ciudadano está suspendido, calificarReporte deja el reporte sin calificar")
    void calificarReporteConCiudadanoSuspendidoNoMarcaReporte() {
        ciudadano.setSuspendido(true);
        Incendio incendio = crearIncendio(ciudadano);

        assertThrows(IllegalStateException.class,
                () -> gestor.calificarReporte(incendio, VERIDICO));

        assertNull(incendio.getCalificadoVeraz());
        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Incendio nulo lanza IllegalArgumentException")
    void incendioNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> gestor.calificarReporte(null, VERIDICO));

        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Incendio sin ciudadano asociado lanza IllegalStateException")
    void incendioSinCiudadanoLanzaExcepcion() {
        Incendio incendio = crearIncendio(null);

        assertThrows(IllegalStateException.class,
                () -> gestor.calificarReporte(incendio, VERIDICO));

        verify(ciudadanoDAO, never()).actualizar(any());
    }

    @Test
    @DisplayName("Constructor sin DAO permite evaluar bonificación sin error")
    void constructorSinDaoFuncionaParaBonificacion() {
        GestorReputacion gestorSinDao = new GestorReputacion();

        int resultado = gestorSinDao.evaluarVeracidad(ciudadano, VERIDICO);

        assertEquals(150, resultado);
        assertEquals(NivelConfiabilidad.PLATA, ciudadano.getNivelConfiabilidad());
    }

    @Test
    @DisplayName("validarAcceso permite ciudadanos activos y rechaza nulos o suspendidos")
    void validarAccesoSegunEstado() {
        assertTrue(gestor.validarAcceso(ciudadano));
        assertFalse(gestor.validarAcceso(null));

        ciudadano.setSuspendido(true);
        assertFalse(gestor.validarAcceso(ciudadano));
    }

    @Test
    @DisplayName("T09: falsa alarma resta 100 con piso en cero, baja a BRONCE y suspende a la 3.ª falta")
    void falsaAlarmaAplicaSancionYRebajaNivelYSuspendeEnTerceraFalta() {
        ciudadano.setPuntosReputacion(120);

        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);
        assertEquals(20, ciudadano.getPuntosReputacion());
        assertEquals(NivelConfiabilidad.BRONCE, ciudadano.getNivelConfiabilidad());
        assertEquals(1, ciudadano.getReportesFalsos());
        assertFalse(ciudadano.isSuspendido());

        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);
        assertEquals(0, ciudadano.getPuntosReputacion());
        assertEquals(2, ciudadano.getReportesFalsos());
        assertFalse(ciudadano.isSuspendido());

        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);
        assertEquals(0, ciudadano.getPuntosReputacion());
        assertEquals(3, ciudadano.getReportesFalsos());
        assertTrue(ciudadano.isSuspendido());
        verify(ciudadanoDAO, times(3)).actualizar(ciudadano);
    }

    private Incendio crearIncendio(Ciudadano autor) {
        return new Incendio("Humo en ladera", new Ubicacion(-0.18, -78.48, "Quito"), autor);
    }
}
