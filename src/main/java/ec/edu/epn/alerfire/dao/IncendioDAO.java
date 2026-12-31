package ec.edu.epn.alerfire.dao;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.EstadoIncendio;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.function.Consumer;

/**
 * Acceso a datos de los reportes de incendio.
 */
public class IncendioDAO {

    /**
     * Busca un reporte por su identificador cargando el ciudadano asociado.
     */
    public Incendio buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Incendio> resultados = session.createQuery(
                            "SELECT i FROM Incendio i LEFT JOIN FETCH i.ciudadano WHERE i.id = :id",
                            Incendio.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultados.isEmpty() ? null : resultados.get(0);
        }
    }

    /**
     * Lista todos los reportes ordenados del más reciente al más antiguo.
     */
    public List<Incendio> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT i FROM Incendio i LEFT JOIN FETCH i.ciudadano ORDER BY i.id DESC",
                            Incendio.class)
                    .getResultList();
        }
    }

    /**
     * Persiste un nuevo reporte de incendio.
     */
    public Incendio guardarNuevo(Incendio incendio) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(incendio);
                tx.commit();
                return incendio;
            } catch (RuntimeException ex) {
                tx.rollback();
                throw ex;
            }
        }
    }

    /**
     * Guarda en una sola transacción la calificación del reporte y el cambio
     * de puntaje del ciudadano. Si algo falla, no se guarda nada.
     *
     * @param incendioId   reporte que se califica
     * @param veraz        true si es verídico, false si es falsa alarma
     * @param reglaPuntaje regla de negocio que se aplica al ciudadano
     * @throws IllegalArgumentException si el reporte no existe
     * @throws IllegalStateException    si ya fue calificado o no tiene ciudadano
     */
    public void guardarCalificacion(Long incendioId, boolean veraz,
                                    Consumer<Ciudadano> reglaPuntaje) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Incendio incendio = session.get(Incendio.class, incendioId);
                validar(incendio);

                incendio.setCalificadoVeraz(veraz);
                if (!veraz) {
                    incendio.setEstado(EstadoIncendio.FALSA_ALARMA);
                }
                reglaPuntaje.accept(incendio.getCiudadano());

                // Hibernate actualiza ambas entidades al confirmar
                tx.commit();
            } catch (RuntimeException ex) {
                tx.rollback();
                throw ex;
            }
        }
    }

    private void validar(Incendio incendio) {
        if (incendio == null) {
            throw new IllegalArgumentException("El reporte no existe");
        }
        if (incendio.estaCalificado()) {
            throw new IllegalStateException("El reporte ya fue calificado");
        }
        if (incendio.getCiudadano() == null) {
            throw new IllegalStateException("El reporte no tiene ciudadano");
        }
    }
}
