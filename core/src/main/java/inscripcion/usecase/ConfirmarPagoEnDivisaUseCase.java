package inscripcion.usecase;

import java.math.BigDecimal;
import java.util.UUID;

import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import inscripcion.exception.InscripcionNoEncontradaException;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;

public class ConfirmarPagoEnDivisaUseCase {
    private final InscripcionRepositoryPort inscripciones;
    private final ExchangeRateServicePort cotizaciones;

    public ConfirmarPagoEnDivisaUseCase(
            InscripcionRepositoryPort inscripciones,
            ExchangeRateServicePort cotizaciones) {
        this.inscripciones = inscripciones;
        this.cotizaciones = cotizaciones;
    }

    public Inscripcion ejecutar(UUID inscripcionId, BigDecimal montoPagadoEnDivisa) {
        Inscripcion inscripcion = inscripciones.buscarPorId(inscripcionId)
                .orElseThrow(() -> new InscripcionNoEncontradaException(inscripcionId));

        BigDecimal tasaCambio = cotizaciones.obtenerTasaCambio(
                inscripcion.getMonedaPago().name(),
                Moneda.ARS.name());

        Inscripcion inscripcionConfirmada =
                inscripcion.confirmarPagoEnDivisa(montoPagadoEnDivisa, tasaCambio);

        return inscripciones.guardar(inscripcionConfirmada);
    }
}
