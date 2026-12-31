package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.model.Ciudadano;
import ec.edu.epn.alerfire.model.Incendio;
import ec.edu.epn.alerfire.model.Ubicacion;
import ec.edu.epn.alerfire.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Implementación concreta de {@link IReporteService} usando Hibernate/H2 y {@link GestorReputacion}.
 */
public class ReporteServiceImpl implements IReporteService {

    private final GestorReputacion gestorReputacion;

    public ReporteServiceImpl() {
        this(new GestorReputacion());
    }

    public ReporteServiceImpl(GestorReputacion gestorReputacion) {
        this.gestorReputacion = gestorReputacion;
    }

    @Override
    public Ciudadano obtenerCiudadanoActualizado(Ciudadano ciudadano) {
        if (ciudadano == null || ciudadano.getId() == null) {
            return ciudadano;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Ciudadano persistido = session.get(Ciudadano.class, ciudadano.getId());
            return persistido != null ? persistido : ciudadano;
        }
    }

    @Override
    public Incendio registrarReporte(Ciudadano ciudadano, String descripcion, Ubicacion ubicacion) {
        Ciudadano vigente = obtenerCiudadanoActualizado(ciudadano);
        if (!gestorReputacion.validarAcceso(vigente)) {
            throw new IllegalStateException(
                    "Registro bloqueado: su cuenta se encuentra suspendida por acumular 3 falsas alarmas.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Ciudadano gestionado = (vigente.getId() != null)
                        ? session.get(Ciudadano.class, vigente.getId())
                        : vigente;
                Incendio nuevo = new Incendio(descripcion, ubicacion, gestionado);
                session.persist(nuevo);
                tx.commit();
                return nuevo;
            } catch (RuntimeException ex) {
                tx.rollback();
                throw ex;
            }
        }
    }
}
