package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Incendio;

import java.util.List;

/**
 * Contrato de servicio para consultar y calificar reportes ciudadanos de incendio (HU-01 / HU-02).
 */
public interface ICalificacionService {

    Incendio buscarIncendioPorId(Long idIncendio);

    List<Incendio> listarIncendios();

    /**
     * Marca el reporte como verídico, suma +50 puntos al ciudadano y retorna el nuevo puntaje.
     */
    int confirmarVeracidad(Incendio incendio, Bombero bombero);

    /**
     * Marca el reporte como falsa alarma, resta 100 puntos al ciudadano (piso 0)
     * y registra una falta con suspensión automática a la tercera falta.
     */
    int sancionarFalsaAlarma(Incendio incendio, Bombero bombero);
}
