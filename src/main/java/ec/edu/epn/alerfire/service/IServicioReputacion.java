package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.NivelConfiabilidad;

/**
 * Contrato de servicio para la gestión de reputación y confiabilidad comunitaria.
 */
public interface IServicioReputacion {

    int evaluarVeracidad(Ciudadano ciudadano, boolean esVeridico);

    NivelConfiabilidad clasificarNivelConfiabilidad(int puntos);

    boolean validarAcceso(Ciudadano ciudadano);
}
