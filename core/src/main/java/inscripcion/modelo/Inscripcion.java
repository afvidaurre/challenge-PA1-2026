package inscripcion.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import divisa.exception.CotizacionInvalidaException;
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

    public static Inscripcion reconstruir(
            UUID id,
            Curso curso,
            String estudianteEmail,
            String estudianteNombre,
            LocalDateTime fechaInscripcion,
            EstadoInscripcion estado,
            BigDecimal montoAbonado,
            Moneda monedaPago) {
        return new Inscripcion(
                id,
                curso,
                estudianteEmail,
                estudianteNombre,
                fechaInscripcion,
                estado,
                montoAbonado,
                monedaPago);
    }
    public Inscripcion confirmarPagoEnDivisa(BigDecimal montoPagadoEnDivisa, BigDecimal tasaCambio) {
        if (estado != EstadoInscripcion.PENDIENTE_PAGO) {
            throw new IllegalStateException("Solo se puede confirmar el pago de una inscripción pendiente");
        }
        if (montoPagadoEnDivisa == null || montoPagadoEnDivisa.signum() <= 0) {
            throw new IllegalArgumentException("El monto pagado debe ser positivo");
        }
        if (tasaCambio == null || tasaCambio.signum() <= 0) {
            throw new CotizacionInvalidaException("La tasa de cambio debe ser positiva");
        }

        BigDecimal montoAbonadoEnMonedaBase = montoPagadoEnDivisa
                .multiply(tasaCambio)
                .setScale(2, RoundingMode.HALF_UP);
        if (montoAbonadoEnMonedaBase.compareTo(curso.getArancel()) < 0) {
            throw new IllegalArgumentException("El pago convertido no cubre el arancel");
        }

        return new Inscripcion(
                id,
                curso,
                estudianteEmail,
                estudianteNombre,
                fechaInscripcion,
                EstadoInscripcion.CONFIRMADA,
                montoAbonadoEnMonedaBase,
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
