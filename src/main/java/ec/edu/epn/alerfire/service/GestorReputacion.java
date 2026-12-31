package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.NivelConfiabilidad;

/**
 * Gestor de negocio para la reputación ciudadana, bonificación de reportes verídicos
 * (HU-01 / T02) y sanción por falsas alarmas con conteo de faltas (HU-02 / T09).
 */
public class GestorReputacion implements IServicioReputacion {

    public static final int PUNTOS_REPORTE_VERIDICO = 50;
    public static final int PENALIZACION_FALSA_ALARMA = 100;
    public static final int PUNTAJE_MINIMO = 0;
    public static final int UMBRAL_NIVEL_PLATA = 100;
    public static final int UMBRAL_NIVEL_ORO = 300;
    public static final int LIMITE_FALSAS_ALARMAS = Ciudadano.LIMITE_FALTAS;

    private final ICiudadanoDAO ciudadanoDAO;

    public GestorReputacion() {
        this.ciudadanoDAO = null;
    }

    public GestorReputacion(ICiudadanoDAO ciudadanoDAO) {
        this.ciudadanoDAO = ciudadanoDAO;
    }

    @Override
    public int evaluarVeracidad(Ciudadano ciudadano, boolean esVeridico) {
        if (ciudadano == null) {
            throw new IllegalArgumentException("El ciudadano no puede ser nulo.");
        }
        if (ciudadano.isSuspendido()) {
            throw new IllegalStateException("El ciudadano se encuentra suspendido preventivamente.");
        }

        if (esVeridico) {
            aplicarBonificacion(ciudadano);
        } else {
            aplicarSancion(ciudadano);
        }

        if (this.ciudadanoDAO != null) {
            this.ciudadanoDAO.actualizar(ciudadano);
        }

        return ciudadano.getPuntosReputacion();
    }

    /**
     * Califica un reporte de incendio si aún no fue calificado (HU-01 CA1 y CA2).
     * Si el reporte ya tiene calificación, conserva la calificación y el puntaje sin cambios.
     *
     * @param incendio   reporte ciudadano a calificar
     * @param esVeridico {@code true} si es verídico, {@code false} si es falsa alarma
     * @return puntaje resultante del ciudadano asociado al reporte
     */
    public int calificarReporte(Incendio incendio, boolean esVeridico) {
        if (incendio == null) {
            throw new IllegalArgumentException("El reporte de incendio no puede ser nulo.");
        }
        if (incendio.getCiudadano() == null) {
            throw new IllegalStateException("El reporte de incendio no tiene un ciudadano asociado.");
        }
        if (incendio.estaCalificado()) {
            return incendio.getCiudadano().getPuntosReputacion();
        }

        int nuevoPuntaje = evaluarVeracidad(incendio.getCiudadano(), esVeridico);
        incendio.setCalificadoVeraz(esVeridico);
        return nuevoPuntaje;
    }

    @Override
    public NivelConfiabilidad clasificarNivelConfiabilidad(int puntos) {
        if (puntos >= UMBRAL_NIVEL_ORO) {
            return NivelConfiabilidad.ORO;
        }
        if (puntos >= UMBRAL_NIVEL_PLATA) {
            return NivelConfiabilidad.PLATA;
        }
        return NivelConfiabilidad.BRONCE;
    }

    @Override
    public boolean validarAcceso(Ciudadano ciudadano) {
        return ciudadano != null && !ciudadano.isSuspendido();
    }

    private void aplicarBonificacion(Ciudadano ciudadano) {
        int nuevoPuntaje = ciudadano.getPuntosReputacion() + PUNTOS_REPORTE_VERIDICO;
        ciudadano.setPuntosReputacion(nuevoPuntaje);
        ciudadano.setNivelConfiabilidad(clasificarNivelConfiabilidad(nuevoPuntaje));
    }

    private void aplicarSancion(Ciudadano ciudadano) {
        int nuevoPuntaje = Math.max(PUNTAJE_MINIMO, ciudadano.getPuntosReputacion() - PENALIZACION_FALSA_ALARMA);
        ciudadano.setPuntosReputacion(nuevoPuntaje);
        ciudadano.setNivelConfiabilidad(clasificarNivelConfiabilidad(nuevoPuntaje));

        ciudadano.setReportesFalsos(ciudadano.getReportesFalsos() + 1);
        ciudadano.suspenderSiAlcanzaLimiteDeFaltas();
    }
}
