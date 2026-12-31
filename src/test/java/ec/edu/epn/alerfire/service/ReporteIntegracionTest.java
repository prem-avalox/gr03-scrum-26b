package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba de integración en H2 para ReporteServiceImpl (HU-02 / T12).
 */
class ReporteIntegracionTest {

    private final ReporteServiceImpl reporteService = new ReporteServiceImpl();

    @AfterEach
    void limpiar() {
        HibernateUtil.shutdown();
    }

    @Test
    void bloqueaRegistroDeCiudadanoSuspendidoYPermiteAlActivo() {
        Ciudadano activo = new Ciudadano("Activo", "activo.t12@epn.edu.ec", "hash", "0991111111");
        Ciudadano suspendido = new Ciudadano("Suspendido", "susp.t12@epn.edu.ec", "hash", "0992222222");
        suspendido.setReportesFalsos(3);
        suspendido.setSuspendido(true);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(activo);
            session.persist(suspendido);
            tx.commit();
        }

        Ubicacion ubicacion = new Ubicacion(-0.20, -78.48, "Quito");
        Incendio creado = reporteService.registrarReporte(activo, "Conato real", ubicacion);
        assertNotNull(creado.getId());

        assertThrows(IllegalStateException.class,
                () -> reporteService.registrarReporte(suspendido, "Intento bloqueado", ubicacion));
    }
}
