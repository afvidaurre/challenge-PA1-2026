package ar.edu.undec.adapter.exchange;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import divisa.exception.CotizacionInvalidaException;
import divisa.modelo.Cotizacion;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

public class ExchangeRateApiAdapter implements ExchangeRateServicePort {

    private static final Duration VIGENCIA_CACHE = Duration.ofMinutes(1);

    private final RestClient restClient;
    private final String apiBaseUrl;
    private final Clock clock;
    private final Map<ParMonedas, CotizacionEnCache> cache = new ConcurrentHashMap<>();

    public ExchangeRateApiAdapter(RestClient restClient, String apiBaseUrl) {
        this(restClient, apiBaseUrl, Clock.systemUTC());
    }

    ExchangeRateApiAdapter(RestClient restClient, String apiBaseUrl, Clock clock) {
        this.restClient = restClient;
        this.apiBaseUrl = apiBaseUrl;
        this.clock = clock;
    }

    @Override
    public BigDecimal obtenerTasaCambio(String monedaOrigen, String monedaDestino) {
        ParMonedas par = new ParMonedas(monedaOrigen, monedaDestino);
        Instant ahora = clock.instant();
        CotizacionEnCache cotizacionEnCache = cache.get(par);

        if (cotizacionEnCache != null && ahora.isBefore(cotizacionEnCache.vigenteHasta())) {
            cotizacionEnCache.cotizacion().validarVigencia(ahora);
            return cotizacionEnCache.cotizacion().getTasa();
        }
        if (cotizacionEnCache != null) {
            cache.remove(par, cotizacionEnCache);
        }

        Cotizacion cotizacion = consultarApi(monedaOrigen, monedaDestino);
        cotizacion.validarVigencia(clock.instant());
        cache.put(par, new CotizacionEnCache(
                cotizacion,
                min(cotizacion.getVigenteHasta(), clock.instant().plus(VIGENCIA_CACHE))));
        return cotizacion.getTasa();
    }

    private Cotizacion consultarApi(String monedaOrigen, String monedaDestino) {
        ExchangeRateResponse respuesta;
        try {
            respuesta = restClient.get()
                    .uri(apiBaseUrl + "/latest?base={base}&symbols={symbols}", monedaOrigen, monedaDestino)
                    .retrieve()
                    .body(ExchangeRateResponse.class);
        } catch (RestClientException exception) {
            throw new ServicioCotizacionNoDisponibleException(
                    "No se pudo obtener la cotización desde el servicio externo",
                    exception);
        }

        if (respuesta == null || respuesta.rates() == null) {
            throw new IllegalStateException("La API de cotizaciones devolvió una respuesta vacía");
        }

        BigDecimal tasa = respuesta.rates().get(monedaDestino);
        if (tasa == null) {
            throw new IllegalStateException(
                    "La API de cotizaciones no devolvió una tasa para " + monedaDestino);
        }

        Instant obtenidaEn = respuesta.obtenidaEn() == null
                ? clock.instant()
                : respuesta.obtenidaEn();
        Instant vigenteHasta = respuesta.vigenteHasta() == null
                ? obtenidaEn.plus(VIGENCIA_CACHE)
                : respuesta.vigenteHasta();

        return Cotizacion.crear(
                Moneda.valueOf(monedaOrigen),
                Moneda.valueOf(monedaDestino),
                tasa,
                obtenidaEn,
                vigenteHasta);
    }

    private Instant min(Instant primero, Instant segundo) {
        return primero.isBefore(segundo) ? primero : segundo;
    }

    private record ParMonedas(String monedaOrigen, String monedaDestino) {
    }

    private record CotizacionEnCache(Cotizacion cotizacion, Instant vigenteHasta) {
    }

    private record ExchangeRateResponse(
            String base,
            Map<String, BigDecimal> rates,
            Instant obtenidaEn,
            Instant vigenteHasta) {
    }
}


