package ec.edu.epn.alerfire.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HU-02 / T10: cambio de la cuenta a suspendida en la 3.ª falta (CA2).
 */
class CiudadanoSuspensionTest {

    private Ciudadano ciudadano;

    @BeforeEach
    void prepararCiudadano() {
        ciudadano = new Ciudadano("Ana Pérez", "ana@epn.edu.ec", "hash", "0991234567");
    }

    @ParameterizedTest(name = "con {0} faltas la cuenta sigue activa")
    @ValueSource(ints = {0, 1, 2})
    void antesDelLimiteLaCuentaSigueActiva(int faltas) {
        ciudadano.setReportesFalsos(faltas);

        ciudadano.suspenderSiAlcanzaLimiteDeFaltas();

        assertFalse(ciudadano.isSuspendido());
    }

    @ParameterizedTest(name = "con {0} faltas la cuenta queda suspendida")
    @ValueSource(ints = {3, 4})
    void desdeLaTerceraFaltaLaCuentaQuedaSuspendida(int faltas) {
        ciudadano.setReportesFalsos(faltas);

        ciudadano.suspenderSiAlcanzaLimiteDeFaltas();

        assertTrue(ciudadano.isSuspendido());
    }

    @Test
    @DisplayName("Una cuenta ya suspendida no se reactiva")
    void cuentaSuspendidaNoSeReactiva() {
        ciudadano.setSuspendido(true);
        ciudadano.setReportesFalsos(1);

        ciudadano.suspenderSiAlcanzaLimiteDeFaltas();

        assertTrue(ciudadano.isSuspendido());
    }

    @Test
    @DisplayName("La suspensión no cambia los puntos ni las faltas")
    void suspenderNoCambiaPuntosNiFaltas() {
        ciudadano.setReportesFalsos(3);

        ciudadano.suspenderSiAlcanzaLimiteDeFaltas();

        assertEquals(100, ciudadano.getPuntosReputacion());
        assertEquals(3, ciudadano.getReportesFalsos());
    }
}
