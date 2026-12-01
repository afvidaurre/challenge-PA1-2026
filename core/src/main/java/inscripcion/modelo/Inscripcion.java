package inscripcion.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import divisa.modelo.Moneda;

public final class Inscripcion {
    private final UUID id;
    private final Curso curso;
    private final String estudianteEmail;
    private final String estudianteNombre;
    private final LocalDateTime fechaInscripcion;
    private final EstadoInscripcion estado;
    private final BigDecimal montoAbonado;
    private final Moneda monedaPago;

    private Inscripcion(
            UUID id,
            Curso curso,
            String estudianteEmail,
            String estudianteNombre,
            LocalDateTime fechaInscripcion,
            EstadoInscripcion estado,
            BigDecimal montoAbonado,
            Moneda monedaPago) {
        this.id = id;
        this.curso = curso;
        this.estudianteEmail = estudianteEmail;
        this.estudianteNombre = estudianteNombre;
        this.fechaInscripcion = fechaInscripcion;
        this.estado = estado;
        this.montoAbonado = montoAbonado;
        this.monedaPago = monedaPago;
    }

    public static Inscripcion crear(
            Curso curso,
            String estudianteEmail,
            String estudianteNombre,
            LocalDateTime fechaInscripcion,
            Moneda monedaPago) {
        if (curso.getEstado() != EstadoCurso.PUBLICADO) {
            throw new IllegalArgumentException("Solo se puede inscribir a un curso publicado");
        }

        return new Inscripcion(
                UUID.randomUUID(),
                curso,
                estudianteEmail,
                estudianteNombre,
                fechaInscripcion,
                EstadoInscripcion.PENDIENTE_PAGO,
                BigDecimal.ZERO,
                monedaPago);
    }

    public UUID getId() {
        return id;
    }

    public Curso getCurso() {
        return curso;
    }

    public String getEstudianteEmail() {
        return estudianteEmail;
    }

    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    public LocalDateTime getFechaInscripcion() {
        return fechaInscripcion;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public BigDecimal getMontoAbonado() {
        return montoAbonado;
    }

    public Moneda getMonedaPago() {
        return monedaPago;
    }
}