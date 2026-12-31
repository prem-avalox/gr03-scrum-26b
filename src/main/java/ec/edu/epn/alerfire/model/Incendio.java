package ec.edu.epn.alerfire.model;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidad principal que representa un reporte ciudadano de conato de incendio.
 */
@Entity
@Table(name = "incendios")
public class Incendio implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoIncendio estado;

    @Embedded
    private Ubicacion ubicacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ciudadano_id")
    private Ciudadano ciudadano;

    /**
     * null = sin calificar, true = verídico, false = falsa alarma.
     */
    @Column(name = "calificado_veraz")
    private Boolean calificadoVeraz;

    public Incendio() {
        this.fechaHora = LocalDateTime.now();
        this.estado = EstadoIncendio.REPORTADO;
    }

    public Incendio(String descripcion, Ubicacion ubicacion, Ciudadano ciudadano) {
        this();
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.ciudadano = ciudadano;
    }

    public boolean estaCalificado() {
        return calificadoVeraz != null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoIncendio getEstado() {
        return estado;
    }

    public void setEstado(EstadoIncendio estado) {
        this.estado = estado;
    }

    public Ubicacion getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Ciudadano getCiudadano() {
        return ciudadano;
    }

    public void setCiudadano(Ciudadano ciudadano) {
        this.ciudadano = ciudadano;
    }

    public Boolean getCalificadoVeraz() {
        return calificadoVeraz;
    }

    public void setCalificadoVeraz(Boolean calificadoVeraz) {
        this.calificadoVeraz = calificadoVeraz;
    }
}
