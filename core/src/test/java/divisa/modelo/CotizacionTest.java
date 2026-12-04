package divisa.modelo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import divisa.exception.CotizacionInvalidaException;

class CotizacionTest {
    private static final Instant OBTENIDA_EN = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant VIGENTE_HASTA = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant AHORA = Instant.parse("2026-01-01T11:00:00Z");

    @Test
    void aceptaCotizacionPositivaYVigente() {
        Cotizacion cotizacion = Cotizacion.crear(
                Moneda.USD,
                Moneda.ARS,
                new BigDecimal("1000.00"),
                OBTENIDA_EN,
                VIGENTE_HASTA);

        assertDoesNotThrow(() -> cotizacion.validarVigencia(AHORA));
    }

    @Test
    void rechazaTasaCeroONegativa() {
        assertThrows(
                CotizacionInvalidaException.class,
                () -> Cotizacion.crear(
                        Moneda.USD,
                        Moneda.ARS,
                        BigDecimal.ZERO,
                        OBTENIDA_EN,
                        VIGENTE_HASTA));

        assertThrows(
                CotizacionInvalidaException.class,
                () -> Cotizacion.crear(
                        Moneda.USD,
                        Moneda.ARS,
                        new BigDecimal("-0.01"),
                        OBTENIDA_EN,
                        VIGENTE_HASTA));
    }

    @Test
    void rechazaCotizacionVencida() {
        Cotizacion cotizacion = Cotizacion.crear(
                Moneda.USD,
                Moneda.ARS,
                new BigDecimal("1000.00"),
                OBTENIDA_EN,
                VIGENTE_HASTA);

        assertThrows(
                CotizacionInvalidaException.class,
                () -> cotizacion.validarVigencia(VIGENTE_HASTA.plusSeconds(1)));
    }
}