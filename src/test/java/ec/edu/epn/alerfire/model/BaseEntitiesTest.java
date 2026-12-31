package ec.edu.epn.alerfire.model;

import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseEntitiesTest {

    @Test
    void ciudadanoNuevoIniciaConValoresBase() {
        Ciudadano ciudadano = new Ciudadano("Ana Pérez", "ana@epn.edu.ec", "hash", "0991234567");

        assertEquals(100, ciudadano.getPuntosReputacion());
        assertEquals(NivelConfiabilidad.PLATA, ciudadano.getNivelConfiabilidad());
        assertEquals(0, ciudadano.getReportesFalsos());
        assertFalse(ciudadano.isSuspendido());
    }

    @Test
    void incendioNuevoIniciaSinCalificarYReportado() {
        Ciudadano ciudadano = new Ciudadano("Luis", "luis@epn.edu.ec", "hash", "0980000000");
        Ubicacion ubicacion = new Ubicacion(-0.1807, -78.4678, "Av. Ladrón de Guevara");
        Incendio incendio = new Incendio("Humo visible en ladera", ubicacion, ciudadano);

        assertEquals(EstadoIncendio.REPORTADO, incendio.getEstado());
        assertFalse(incendio.estaCalificado());
        assertNull(incendio.getCalificadoVeraz());
        assertNotNull(incendio.getFechaHora());

        incendio.setCalificadoVeraz(true);
        assertTrue(incendio.estaCalificado());
    }

    @Test
    void ubicacionComparaPorValor() {
        Ubicacion a = new Ubicacion(-0.21, -78.49, "Quito Centro");
        Ubicacion b = new Ubicacion(-0.21, -78.49, "Quito Centro");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void bomberoConservaCargoYEstacion() {
        Bombero bombero = new Bombero("Carlos", "carlos@epn.edu.ec", "hash", "Capitán", "Estación Central");

        assertEquals("Capitán", bombero.getCargo());
        assertEquals("Estación Central", bombero.getEstacion());
    }

    @Test
    void hibernatePersisteEntidadesBaseEnH2() {
        Transaction tx = null;
        Long incendioId;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Ciudadano ciudadano = new Ciudadano("María", "maria.test@epn.edu.ec", "hash", "0990001111");
            session.persist(ciudadano);

            Incendio incendio = new Incendio(
                    "Conato en quebrada",
                    new Ubicacion(-0.19, -78.48, "Quito Norte"),
                    ciudadano
            );
            session.persist(incendio);
            tx.commit();
            incendioId = incendio.getId();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            HibernateUtil.shutdown();
        }

        assertNotNull(incendioId);
    }
}
