package ec.edu.epn.alerfire.service;

import ec.edu.epn.alerfire.dao.IncendioDAO;
import ec.edu.epn.alerfire.model.Bombero;
import ec.edu.epn.alerfire.model.Incendio;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementación concreta que integra {@link IncendioDAO} con {@link GestorReputacion}.
 */
public class CalificacionServiceImpl implements ICalificacionService {

    private final IncendioDAO incendioDAO;
    private final GestorReputacion gestorReputacion;

    public CalificacionServiceImpl() {
        this(new IncendioDAO(), new GestorReputacion());
    }

    public CalificacionServiceImpl(IncendioDAO incendioDAO, GestorReputacion gestorReputacion) {
        this.incendioDAO = incendioDAO;
        this.gestorReputacion = gestorReputacion;
    }

    @Override
    public Incendio buscarIncendioPorId(Long idIncendio) {
        return incendioDAO.buscarPorId(idIncendio);
    }

    @Override
    public List<Incendio> listarIncendios() {
        return incendioDAO.listarTodos();
    }

    @Override
    public int confirmarVeracidad(Incendio incendio, Bombero bombero) {
        return aplicarCalificacion(incendio, true);
    }

    @Override
    public int sancionarFalsaAlarma(Incendio incendio, Bombero bombero) {
        return aplicarCalificacion(incendio, false);
    }

    private int aplicarCalificacion(Incendio incendio, boolean esVeridico) {
        if (incendio == null || incendio.getId() == null) {
            throw new IllegalArgumentException("El reporte debe existir para ser calificado.");
        }
        AtomicInteger nuevoPuntaje = new AtomicInteger();
        incendioDAO.guardarCalificacion(incendio.getId(), esVeridico, ciudadano -> {
            int puntaje = gestorReputacion.evaluarVeracidad(ciudadano, esVeridico);
            nuevoPuntaje.set(puntaje);
        });
        return nuevoPuntaje.get();
    }
}
