package ec.edu.epn.alerfire.model;

import javax.persistence.*;

/**
 * Representa a un ciudadano que reporta conatos de incendio y acumula reputación.
 */
@Entity
@Table(name = "ciudadanos")
public class Ciudadano extends Usuario {

    /** Número de falsas alarmas con el que la cuenta queda suspendida (HU-02, CA2). */
    public static final int LIMITE_FALTAS = 3;

    @Column(length = 20)
    private String telefono;

    @Column(name = "puntos_reputacion", nullable = false)
    private int puntosReputacion = 100;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_confiabilidad", nullable = false, length = 20)
    private NivelConfiabilidad nivelConfiabilidad = NivelConfiabilidad.PLATA;

    @Column(name = "reportes_falsos", nullable = false)
    private int reportesFalsos = 0;

    @Column(name = "suspendido", nullable = false)
    private boolean suspendido = false;

    public Ciudadano() {
        super();
    }

    public Ciudadano(String nombre, String email, String password, String telefono) {
        super(nombre, email, password);
        this.telefono = telefono;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getPuntosReputacion() {
        return puntosReputacion;
    }

    public void setPuntosReputacion(int puntosReputacion) {
        this.puntosReputacion = puntosReputacion;
    }

    public NivelConfiabilidad getNivelConfiabilidad() {
        return nivelConfiabilidad;
    }

    public void setNivelConfiabilidad(NivelConfiabilidad nivelConfiabilidad) {
        this.nivelConfiabilidad = nivelConfiabilidad;
    }

    public int getReportesFalsos() {
        return reportesFalsos;
    }

    public void setReportesFalsos(int reportesFalsos) {
        this.reportesFalsos = reportesFalsos;
    }

    public boolean isSuspendido() {
        return suspendido;
    }

    public void setSuspendido(boolean suspendido) {
        this.suspendido = suspendido;
    }

    /**
     * Suspende la cuenta cuando el ciudadano alcanza el límite de faltas (HU-02 / T10).
     * Debe llamarse después de aumentar el número de reportes falsos.
     */
    public void suspenderSiAlcanzaLimiteDeFaltas() {
        if (reportesFalsos >= LIMITE_FALTAS) {
            suspendido = true;
        }
    }
}
