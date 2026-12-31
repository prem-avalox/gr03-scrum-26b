package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;

/**
 * Contrato de servicio para registrar reportes ciudadanos de conato de incendio (HU-02 / T12).
 */
public interface IReporteService {

    Incendio registrarReporte(Ciudadano ciudadano, String descripcion, Ubicacion ubicacion);
}
