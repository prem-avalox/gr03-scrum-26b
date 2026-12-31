package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * HU-02 / T08: pruebas de la sanción de -100 puntos y del conteo de faltas (CA1).
 */
@ExtendWith(MockitoExtension.class)
class GestorReputacionSancionTest {

    private static final boolean FALSA_ALARMA = false;

    @Mock
    private ICiudadanoDAO ciudadanoDAO;

    @InjectMocks
    private GestorReputacion gestor;

    private Ciudadano ciudadano;

    @BeforeEach
    void prepararCiudadano() {
        ciudadano = new Ciudadano("Ana Pérez", "ana@epn.edu.ec", "hash", "0991234567");
    }

    @Test
    @DisplayName("CA1: una falsa alarma resta 100 puntos")
    void falsaAlarmaResta100Puntos() {
        ciudadano.setPuntosReputacion(250);

        int puntaje = gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);

        assertEquals(150, puntaje);
        assertEquals(150, ciudadano.getPuntosReputacion());
    }

    @Test
    @DisplayName("CA1: el puntaje no baja de cero")
    void puntajeNoBajaDeCero() {
        ciudadano.setPuntosReputacion(60);

        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);

        assertEquals(0, ciudadano.getPuntosReputacion());
    }

    @Test
    @DisplayName("CA1: una falsa alarma aumenta en uno el número de faltas")
    void falsaAlarmaAumentaUnaFalta() {
        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);

        assertEquals(1, ciudadano.getReportesFalsos());
    }

    @Test
    @DisplayName("Con dos faltas la cuenta sigue activa")
    void dosFaltasNoSuspenden() {
        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);
        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);

        assertEquals(2, ciudadano.getReportesFalsos());
        assertFalse(ciudadano.isSuspendido());
    }

    @Test
    @DisplayName("La sanción se guarda una sola vez mediante el DAO")
    void sancionSeGuardaUnaVez() {
        gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA);

        verify(ciudadanoDAO, times(1)).actualizar(ciudadano);
    }

    @Test
    @DisplayName("Un ciudadano suspendido no se vuelve a sancionar ni a guardar")
    void suspendidoNoSeSancionaDeNuevo() {
        ciudadano.setSuspendido(true);

        assertThrows(IllegalStateException.class,
                () -> gestor.evaluarVeracidad(ciudadano, FALSA_ALARMA));

        assertEquals(100, ciudadano.getPuntosReputacion());
        assertEquals(0, ciudadano.getReportesFalsos());
        verify(ciudadanoDAO, never()).actualizar(any());
    }
}
