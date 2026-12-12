package ar.edu.undec.adapter.persistence.inscripcion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import ar.edu.undec.adapter.persistence.curso.CursoEntity;
import curso.modelo.Curso;
import divisa.modelo.Moneda;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "inscripciones")
public class InscripcionEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private CursoEntity curso;

    @Column(name = "estudiante_email", nullable = false)
    private String estudianteEmail;

    @Column(name = "estudiante_nombre", nullable = false)
    private String estudianteNombre;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDateTime fechaInscripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoInscripcion estado;

    @Column(name = "monto_abonado", nullable = false, precision = 19, scale = 2)
    private BigDecimal montoAbonado;

    @Enumerated(EnumType.STRING)
    @Column(name = "moneda_pago", nullable = false, length = 3)
    private Moneda monedaPago;

    protected InscripcionEntity() {
        // Constructor requerido por JPA.
    }

    static InscripcionEntity desdeDominio(Inscripcion inscripcion, CursoEntity curso) {
        InscripcionEntity entidad = new InscripcionEntity();
        entidad.id = inscripcion.getId();
        entidad.curso = curso;
        entidad.estudianteEmail = inscripcion.getEstudianteEmail();
        entidad.estudianteNombre = inscripcion.getEstudianteNombre();
        entidad.fechaInscripcion = inscripcion.getFechaInscripcion();
        entidad.estado = inscripcion.getEstado();
        entidad.montoAbonado = inscripcion.getMontoAbonado();
        entidad.monedaPago = inscripcion.getMonedaPago();
        return entidad;
    }

    Inscripcion aDominio(Curso curso) {
        return Inscripcion.reconstruir(
                id,
                curso,
                estudianteEmail,
                estudianteNombre,
                fechaInscripcion,
                estado,
                montoAbonado,
                monedaPago);
    }

    UUID getCursoId() {
        return curso.getId();
    }
}
