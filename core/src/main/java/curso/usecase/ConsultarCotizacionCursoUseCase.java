package curso.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

import curso.exception.CursoNoEncontradoException;
import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import divisa.exception.CotizacionInvalidaException;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;

public class ConsultarCotizacionCursoUseCase {
    private static final int ESCALA_MONETARIA = 2;

    private final CursoRepositoryPort cursos;
    private final ExchangeRateServicePort cotizaciones;

    public ConsultarCotizacionCursoUseCase(
            CursoRepositoryPort cursos,
            ExchangeRateServicePort cotizaciones) {
        this.cursos = cursos;
        this.cotizaciones = cotizaciones;
    }

    public BigDecimal ejecutar(UUID cursoId, Moneda monedaDestino) {
        Curso curso = cursos.buscarPorId(cursoId)
                .orElseThrow(() -> new CursoNoEncontradoException(cursoId));

        if (monedaDestino == Moneda.ARS) {
            return curso.getArancel().setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }

        BigDecimal tasaCambio = cotizaciones.obtenerTasaCambio(
                monedaDestino.name(),
                Moneda.ARS.name());
        if (tasaCambio == null || tasaCambio.signum() <= 0) {
            throw new CotizacionInvalidaException("La tasa de cambio debe ser positiva");
        }

        return curso.getArancel().divide(
                tasaCambio,
                ESCALA_MONETARIA,
                RoundingMode.HALF_UP);
    }
}
