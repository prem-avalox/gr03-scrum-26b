package ec.edu.epn.alerfire.model;

/**
 * Niveles de confiabilidad comunitaria según el puntaje del ciudadano.
 */
public enum NivelConfiabilidad {
    BRONCE("Bronce (< 100 pts)"),
    PLATA("Plata (100 - 299 pts)"),
    ORO("Oro (>= 300 pts)");

    private final String descripcion;

    NivelConfiabilidad(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
