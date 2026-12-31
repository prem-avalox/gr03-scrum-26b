package ec.edu.epn.alerfire.model;

import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de integración del mapeo Hibernate sobre H2 (HU-01, T03).
 */
class MapeoReputacionTest {

    @AfterEach
    void cerrarHibernate() {
        HibernateUtil.shutdown();
    }

    @Test
    void persisteYRecuperaPuntajeYNivelDelCiudadano() {
        Ciudadano ciudadano = new Ciudadano("Eva", "eva.t03@epn.edu.ec", "hash", "0990000000");
        ciudadano.setPuntosReputacion(310);
        ciudadano.setNivelConfiabilidad(NivelConfiabilidad.ORO);

        guardar(ciudadano);

        // Una sesión nueva obliga a leer desde H2 y no desde la caché
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Ciudadano guardado = session.get(Ciudadano.class, ciudadano.getId());

            assertEquals(310, guardado.getPuntosReputacion());
            assertEquals(NivelConfiabilidad.ORO, guardado.getNivelConfiabilidad());
        }
    }

    @Test
    void persisteYRecuperaLaCalificacionDelIncendio() {
        Ciudadano ciudadano = new Ciudadano("Leo", "leo.t03@epn.edu.ec", "hash", "0980000000");
        Ubicacion ubicacion = new Ubicacion(-0.19, -78.48, "Quito Norte");
        Incendio veridico = new Incendio("Humo en quebrada", ubicacion, ciudadano);
        veridico.setCalificadoVeraz(true);
        Incendio falso = new Incendio("Reporte infundado", ubicacion, ciudadano);
        falso.setCalificadoVeraz(false);
        Incendio sinCalificar = new Incendio("Reporte pendiente", ubicacion, ciudadano);

        guardar(ciudadano, veridico, falso, sinCalificar);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            assertEquals(Boolean.TRUE,
                    session.get(Incendio.class, veridico.getId()).getCalificadoVeraz());
            assertEquals(Boolean.FALSE,
                    session.get(Incendio.class, falso.getId()).getCalificadoVeraz());
            assertNull(session.get(Incendio.class, sinCalificar.getId()).getCalificadoVeraz());
        }
    }

    private void guardar(Object... entidades) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            for (Object entidad : entidades) {
                session.persist(entidad);
            }
            tx.commit();
        }
    }
}