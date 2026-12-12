package ar.edu.undec.adapter.exchange;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
            return cotizacionEnCache.tasa();
        }
        if (cotizacionEnCache != null) {
            cache.remove(par, cotizacionEnCache);
        }

        BigDecimal tasa = consultarApi(monedaOrigen, monedaDestino);
        cache.put(par, new CotizacionEnCache(tasa, clock.instant().plus(VIGENCIA_CACHE)));
        return tasa;
    }

    private BigDecimal consultarApi(String monedaOrigen, String monedaDestino) {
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

        return tasa;
    }

    private record ParMonedas(String monedaOrigen, String monedaDestino) {
    }

    private record CotizacionEnCache(BigDecimal tasa, Instant vigenteHasta) {
    }

    private record ExchangeRateResponse(String base, Map<String, BigDecimal> rates) {
    }
}

