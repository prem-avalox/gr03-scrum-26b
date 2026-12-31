package ec.edu.epn.alerfire.dao;

import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Usuario;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

/**
 * Acceso a datos para consultar y persistir usuarios (Bombero y Ciudadano).
 */
public class UsuarioDAO {

    public long contarUsuarios() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("SELECT COUNT(u.id) FROM Usuario u", Long.class)
                    .getSingleResult();
        }
    }

    public Bombero buscarPrimerBombero() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Bombero> bomberos = session.createQuery(
                            "SELECT b FROM Bombero b ORDER BY b.id ASC", Bombero.class)
                    .setMaxResults(1)
                    .getResultList();
            return bomberos.isEmpty() ? null : bomberos.get(0);
        }
    }

    public List<Ciudadano> listarCiudadanos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT c FROM Ciudadano c ORDER BY c.id ASC", Ciudadano.class)
                    .getResultList();
        }
    }

    public Ciudadano buscarCiudadanoPorId(Long id) {
        if (id == null) {
            return null;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Ciudadano.class, id);
        }
    }

    public void guardar(Usuario usuario) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(usuario);
                tx.commit();
            } catch (RuntimeException ex) {
                tx.rollback();
                throw ex;
            }
        }
    }
}
