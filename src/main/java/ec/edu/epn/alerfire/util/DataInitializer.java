package ec.edu.epn.alerfire.util;

import ec.edu.epn.alerfire.dao.IncendioDAO;
import ec.edu.epn.alerfire.dao.UsuarioDAO;
import ec.edu.epn.alerfire.model.*;

/**
 * Carga datos iniciales en H2 al iniciar la aplicación si la base está vacía.
 */
public final class DataInitializer {

    private DataInitializer() {
    }

    public static void inicializarDatos() {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        if (usuarioDAO.contarUsuarios() > 0) {
            return;
        }

        IncendioDAO incendioDAO = new IncendioDAO();

        Bombero bombero = new Bombero(
                "Cap. Carlos Torres", "bombero@alerfire.ec", "1234", "Capitán", "Estación Central");
        usuarioDAO.guardar(bombero);

        Ciudadano ana = new Ciudadano(
                "Ana Pérez", "ciudadano@alerfire.ec", "1234", "0991112233");
        usuarioDAO.guardar(ana);

        Ciudadano luis = new Ciudadano(
                "Luis Mora", "reincidente@alerfire.ec", "1234", "0984445566");
        luis.setPuntosReputacion(50);
        luis.setNivelConfiabilidad(NivelConfiabilidad.BRONCE);
        luis.setReportesFalsos(2);
        usuarioDAO.guardar(luis);

        Incendio enAtencion = new Incendio(
                "Quema de maleza cerca de viviendas en Guápulo",
                new Ubicacion(-0.2045, -78.4712, "Av. De los Conquistadores"),
                ana);
        enAtencion.setEstado(EstadoIncendio.EN_PROCESO_DE_ATENCION);
        incendioDAO.guardarNuevo(enAtencion);

        Incendio reportado = new Incendio(
                "Columna de humo visible en quebrada Bellavista",
                new Ubicacion(-0.1890, -78.4795, "Calle José Bosmediano"),
                ana);
        incendioDAO.guardarNuevo(reportado);

        Incendio reincidente = new Incendio(
                "Posible conato reportado en La Floresta",
                new Ubicacion(-0.2098, -78.4850, "Av. Coruña y Madrid"),
                luis);
        reincidente.setEstado(EstadoIncendio.EN_PROCESO_DE_ATENCION);
        incendioDAO.guardarNuevo(reincidente);
    }
}
