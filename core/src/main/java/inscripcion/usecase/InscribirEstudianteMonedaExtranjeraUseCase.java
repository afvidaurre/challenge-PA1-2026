package inscripcion.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import curso.exception.CursoNoEncontradoException;
import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import divisa.exception.CotizacionInvalidaException;
import divisa.modelo.Cotizacion;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import inscripcion.exception.CupoCursoCompletoException;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;

public class InscribirEstudianteMonedaExtranjeraUseCase {
    private static final Set<EstadoInscripcion> ESTADOS_QUE_OCUPAN_CUPO = Set.of(
            EstadoInscripcion.PENDIENTE_PAGO,
            EstadoInscripcion.CONFIRMADA);
    private static final int ESCALA_MONETARIA = 2;

    private final CursoRepositoryPort cursos;
    private final InscripcionRepositoryPort inscripciones;
    private final ExchangeRateServicePort cotizaciones;

    public InscribirEstudianteMonedaExtranjeraUseCase(
            CursoRepositoryPort cursos,
            InscripcionRepositoryPort inscripciones,
            ExchangeRateServicePort cotizaciones) {
        this.cursos = cursos;
        this.inscripciones = inscripciones;
        this.cotizaciones = cotizaciones;
    }

    public ResultadoInscripcionEnDivisa ejecutar(
            UUID cursoId,
            String estudianteEmail,
            String estudianteNombre,
            Moneda monedaPago) {
        Curso curso = cursos.buscarPorId(cursoId)
                .orElseThrow(() -> new CursoNoEncontradoException(cursoId));

        long inscripcionesQueOcupanCupo =
                inscripciones.contarPorCursoYEstados(cursoId, ESTADOS_QUE_OCUPAN_CUPO);
        if (inscripcionesQueOcupanCupo >= curso.getCupoMaximo()) {
            throw new CupoCursoCompletoException(cursoId);
        }

        BigDecimal montoRequerido = calcularMontoEnDivisa(curso.getArancel(), monedaPago);
        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                estudianteEmail,
                estudianteNombre,
                LocalDateTime.now(),
                monedaPago);
        Inscripcion inscripcionGuardada = inscripciones.guardar(inscripcion);

        return new ResultadoInscripcionEnDivisa(inscripcionGuardada, montoRequerido);
    }

    private BigDecimal calcularMontoEnDivisa(BigDecimal arancelEnPesos, Moneda monedaPago) {
        if (monedaPago == Moneda.ARS) {
            return arancelEnPesos.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }

        Cotizacion cotizacion = cotizaciones.obtenerCotizacion(monedaPago, Moneda.ARS);
        cotizacion.validarVigencia(Instant.now());

        if (cotizacion.getMonedaOrigen() != monedaPago
                || cotizacion.getMonedaDestino() != Moneda.ARS) {
            throw new CotizacionInvalidaException(
                    "La cotización no coincide con las monedas solicitadas");
        }

        return arancelEnPesos.divide(
                cotizacion.getTasa(),
                ESCALA_MONETARIA,
                RoundingMode.HALF_UP);
    }
}
