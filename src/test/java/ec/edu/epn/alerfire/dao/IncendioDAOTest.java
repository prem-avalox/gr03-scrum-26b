package ec.edu.epn.alerfire.dao;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.NivelConfiabilidad;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class IncendioDAOTest {

    private final IncendioDAO dao = new IncendioDAO();
    private final Consumer<Ciudadano> bonificar = c -> {
        c.setPuntosReputacion(c.getPuntosReputacion() + 50);
        c.setNivelConfiabilidad(NivelConfiabilidad.PLATA);
    };
    private Long incendioId;

    @BeforeEach
    void crearReporte() {
        Ciudadano ciudadano = new Ciudadano("Ana", "ana.t04@epn.edu.ec", "hash", "0990000000");
        Incendio incendio = new Incendio("Humo en quebrada",
                new Ubicacion(-0.19, -78.48, "Quito Norte"), ciudadano);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(ciudadano);
            session.persist(incendio);
            tx.commit();
        }
        incendioId = incendio.getId();
    }

    @AfterEach
    void cerrarHibernate() {
        HibernateUtil.shutdown();
    }

    @Test
    void guardaLaCalificacionYElPuntaje() {
        dao.guardarCalificacion(incendioId, true, bonificar);

        verificar(Boolean.TRUE, 150);
    }

    @Test
    void noPermiteCalificarDosVeces() {
        dao.guardarCalificacion(incendioId, true, bonificar);

        assertThrows(IllegalStateException.class,
                () -> dao.guardarCalificacion(incendioId, true, bonificar));
        verificar(Boolean.TRUE, 150);
    }

    @Test
    void noGuardaNadaSiLaReglaFalla() {
        Consumer<Ciudadano> reglaConError = c -> {
            c.setPuntosReputacion(999);
            throw new IllegalStateException("fallo simulado");
        };

        assertThrows(IllegalStateException.class,
                () -> dao.guardarCalificacion(incendioId, true, reglaConError));
        verificar(null, 100);
    }

    @Test
    void rechazaUnReporteInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> dao.guardarCalificacion(-1L, true, bonificar));
    }

    private void verificar(Boolean calificacion, int puntos) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Incendio guardado = session.get(Incendio.class, incendioId);

            assertEquals(calificacion, guardado.getCalificadoVeraz());
            assertEquals(puntos, guardado.getCiudadano().getPuntosReputacion());
        }
    }
}