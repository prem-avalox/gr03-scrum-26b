package ec.edu.epn.alerfire.model;

/**
 * Estados del ciclo de vida de un reporte de incendio.
 */
public enum EstadoIncendio {
    REPORTADO("Reportado"),
    EN_PROCESO_DE_ATENCION("En Proceso de Atención"),
    NO_CONTROLADO("No Controlado"),
    BAJO_CONTROL("Bajo Control"),
    EXTINTO("Extinto"),
    FALSA_ALARMA("Falsa Alarma");

    private final String descripcion;

    EstadoIncendio(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
