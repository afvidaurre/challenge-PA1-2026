package divisa.modelo;

import java.math.BigDecimal;
import java.time.Instant;

import divisa.exception.CotizacionInvalidaException;

public final class Cotizacion {
    private final Moneda monedaOrigen;
    private final Moneda monedaDestino;
    private final BigDecimal tasa;
    private final Instant obtenidaEn;
    private final Instant vigenteHasta;

    private Cotizacion(
            Moneda monedaOrigen,
            Moneda monedaDestino,
            BigDecimal tasa,
            Instant obtenidaEn,
            Instant vigenteHasta) {
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.tasa = tasa;
        this.obtenidaEn = obtenidaEn;
        this.vigenteHasta = vigenteHasta;
    }

    public static Cotizacion crear(
            Moneda monedaOrigen,
            Moneda monedaDestino,
            BigDecimal tasa,
            Instant obtenidaEn,
            Instant vigenteHasta) {
        if (tasa == null || tasa.signum() <= 0) {
            throw new CotizacionInvalidaException("La tasa de cambio debe ser positiva");
        }

        return new Cotizacion(monedaOrigen, monedaDestino, tasa, obtenidaEn, vigenteHasta);
    }

    public void validarVigencia(Instant ahora) {
        if (ahora == null || vigenteHasta == null || !ahora.isBefore(vigenteHasta)) {
            throw new CotizacionInvalidaException("La cotización está vencida");
        }
    }

    public Moneda getMonedaOrigen() {
        return monedaOrigen;
    }

    public Moneda getMonedaDestino() {
        return monedaDestino;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    public Instant getObtenidaEn() {
        return obtenidaEn;
    }

    public Instant getVigenteHasta() {
        return vigenteHasta;
    }
}
