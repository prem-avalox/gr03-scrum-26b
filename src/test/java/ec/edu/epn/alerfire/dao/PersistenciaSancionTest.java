package ec.edu.epn.alerfire.dao;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de integración en H2 de las faltas y el estado de la cuenta (HU-02, T11).
 */
class PersistenciaSancionTest {

    private final IncendioDAO dao = new IncendioDAO();
    private final Consumer<Ciudadano> sancionar = c -> {
        c.setReportesFalsos(c.getReportesFalsos() + 1);
        c.setSuspendido(c.getReportesFalsos() >= 3);
    };

    @AfterEach
    void cerrarHibernate() {
        HibernateUtil.shutdown();
    }

    @Test
    void persisteLaPrimeraFaltaSinSuspenderLaCuenta() {
        Ciudadano ciudadano = crearCiudadano(0);

        dao.guardarCalificacion(crearReporte(ciudadano), false, sancionar);

        verificar(ciudadano.getId(), 1, false);
    }

    @Test
    void persisteLaSuspensionEnLaTerceraFalta() {
        Ciudadano ciudadano = crearCiudadano(2);

        dao.guardarCalificacion(crearReporte(ciudadano), false, sancionar);

        verificar(ciudadano.getId(), 3, true);
    }

    private Ciudadano crearCiudadano(int faltasPrevias) {
        Ciudadano ciudadano = new Ciudadano("Luis", "luis.t11@epn.edu.ec", "hash", "0990000000");
        ciudadano.setReportesFalsos(faltasPrevias);
        guardar(ciudadano);
        return ciudadano;
    }

    private Long crearReporte(Ciudadano ciudadano) {
        Incendio incendio = new Incendio("Reporte infundado",
                new Ubicacion(-0.19, -78.48, "Quito Norte"), ciudadano);
        guardar(incendio);
        return incendio.getId();
    }

    private void guardar(Object entidad) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(entidad);
            tx.commit();
        }
    }

    // Lee en una sesión nueva para comprobar lo guardado en H2
    private void verificar(Long id, int faltas, boolean suspendido) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Ciudadano guardado = session.get(Ciudadano.class, id);

            assertEquals(faltas, guardado.getReportesFalsos());
            assertEquals(suspendido, guardado.isSuspendido());
        }
    }
}