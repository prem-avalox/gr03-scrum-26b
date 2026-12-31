package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Incendio;

/**
 * Contrato de servicio para consultar y calificar reportes ciudadanos de incendio (HU-01 / T05).
 */
public interface ICalificacionService {

    Incendio buscarIncendioPorId(Long idIncendio);

    /**
     * Marca el reporte como verídico, suma +50 puntos al ciudadano y retorna el nuevo puntaje.
     */
    int confirmarVeracidad(Incendio incendio, Bombero bombero);
}
