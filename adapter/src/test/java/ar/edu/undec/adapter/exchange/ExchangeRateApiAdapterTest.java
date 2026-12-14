package ar.edu.undec.adapter.exchange;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import java.io.IOException;

import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;

import divisa.exception.CotizacionInvalidaException;
class ExchangeRateApiAdapterTest {

    @Test
    void obtieneLaTasaDeCambioDesdeLaApiExterna() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                  "base": "USD",
                                  "rates": {
                                    "ARS": 1234.56
                                  }
                                }
                                """,
                        MediaType.APPLICATION_JSON));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(restClientBuilder.build(), "https://cotizaciones.test");

        BigDecimal tasa = adaptador.obtenerTasaCambio("USD", "ARS");

        assertThat(tasa).isEqualByComparingTo("1234.56");
        servidor.verify();
    }

    @Test
    void transformaUnError503DeLaApiEnServicioCotizacionNoDisponible() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(restClientBuilder.build(), "https://cotizaciones.test");

        assertThatThrownBy(() -> adaptador.obtenerTasaCambio("USD", "ARS"))
                .isInstanceOf(ServicioCotizacionNoDisponibleException.class);

        servidor.verify();
    }

    @Test
    void transformaUnError404DeLaApiEnServicioCotizacionNoDisponible() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(restClientBuilder.build(), "https://cotizaciones.test");

        assertThatThrownBy(() -> adaptador.obtenerTasaCambio("USD", "ARS"))
                .isInstanceOf(ServicioCotizacionNoDisponibleException.class);

        servidor.verify();
    }
    @Test
    void reutilizaLaCotizacionEnCacheParaElMismoParDeMonedas() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                  "base": "USD",
                                  "rates": {
                                    "ARS": 1234.56
                                  }
                                }
                                """,
                        MediaType.APPLICATION_JSON));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(restClientBuilder.build(), "https://cotizaciones.test");

        BigDecimal primeraConsulta = adaptador.obtenerTasaCambio("USD", "ARS");
        BigDecimal segundaConsulta = adaptador.obtenerTasaCambio("USD", "ARS");

        assertThat(primeraConsulta).isEqualByComparingTo("1234.56");
        assertThat(segundaConsulta).isEqualByComparingTo("1234.56");
        servidor.verify();
    }

    @Test
    void vuelveAConsultarLaApiCuandoLaCotizacionEnCacheVence() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {"base":"USD","rates":{"ARS":1234.56},"obtenidaEn":"2026-12-14T09:00:00Z","vigenteHasta":"2099-12-31T23:59:59Z"}
                                """,
                        MediaType.APPLICATION_JSON));
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {"base":"USD","rates":{"ARS":1300.00},"obtenidaEn":"2026-12-14T09:00:00Z","vigenteHasta":"2099-12-31T23:59:59Z"}
                                """,
                        MediaType.APPLICATION_JSON));

        MutableClock reloj = new MutableClock(
                Instant.parse("2026-12-10T12:00:00Z"),
                ZoneOffset.UTC);
        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(
                        restClientBuilder.build(),
                        "https://cotizaciones.test",
                        reloj);

        BigDecimal primeraConsulta = adaptador.obtenerTasaCambio("USD", "ARS");
        reloj.avanzar(Duration.ofMinutes(1));
        BigDecimal consultaVencida = adaptador.obtenerTasaCambio("USD", "ARS");

        assertThat(primeraConsulta).isEqualByComparingTo("1234.56");
        assertThat(consultaVencida).isEqualByComparingTo("1300.00");
        servidor.verify();
    }

    @Test
    void transformaUnTimeoutDeLaApiEnServicioCotizacionNoDisponible() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withException(new IOException("timeout de prueba")));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(restClientBuilder.build(), "https://cotizaciones.test");

        assertThatThrownBy(() -> adaptador.obtenerTasaCambio("USD", "ARS"))
                .isInstanceOf(ServicioCotizacionNoDisponibleException.class);

        servidor.verify();
    }

    @Test
    void rechazaUnaCotizacionExternaVencida() {
        Instant ahora = Instant.parse("2026-12-14T10:00:00Z");
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);

        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                  "base": "USD",
                                  "rates": { "ARS": 1000.00 },
                                  "obtenidaEn": "2026-12-14T09:00:00Z",
                                  "vigenteHasta": "2026-12-14T09:59:00Z"
                                }
                                """,
                        MediaType.APPLICATION_JSON));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(
                        restClientBuilder.build(),
                        "https://cotizaciones.test",
                        reloj);

        assertThatThrownBy(() -> adaptador.obtenerTasaCambio("USD", "ARS"))
                .isInstanceOf(CotizacionInvalidaException.class);

        servidor.verify();
    }

    @Test
    void aceptaUnaCotizacionExternaVigente() {
        Instant ahora = Instant.parse("2026-12-14T10:00:00Z");
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);

        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(restClientBuilder).build();
        servidor.expect(requestTo("https://cotizaciones.test/latest?base=USD&symbols=ARS"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                  "base": "USD",
                                  "rates": { "ARS": 1000.00 },
                                  "obtenidaEn": "2026-12-14T09:00:00Z",
                                  "vigenteHasta": "2026-12-14T11:00:00Z"
                                }
                                """,
                        MediaType.APPLICATION_JSON));

        ExchangeRateApiAdapter adaptador =
                new ExchangeRateApiAdapter(
                        restClientBuilder.build(),
                        "https://cotizaciones.test",
                        reloj);

        BigDecimal tasa = adaptador.obtenerTasaCambio("USD", "ARS");

        assertThat(tasa).isEqualByComparingTo("1000.00");
        servidor.verify();
    }

    private static final class MutableClock extends Clock {
        private Instant instante;
        private final ZoneId zona;

        private MutableClock(Instant instante, ZoneId zona) {
            this.instante = instante;
            this.zona = zona;
        }

        @Override
        public ZoneId getZone() {
            return zona;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return new MutableClock(instante, zona);
        }

        @Override
        public Instant instant() {
            return instante;
        }

        private void avanzar(Duration duracion) {
            instante = instante.plus(duracion);
        }
    }
}



