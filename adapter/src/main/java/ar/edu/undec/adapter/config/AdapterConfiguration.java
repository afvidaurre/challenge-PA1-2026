package ar.edu.undec.adapter.config;

import ar.edu.undec.adapter.exchange.ExchangeRateApiAdapter;
import curso.output.CursoRepositoryPort;
import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import divisa.output.ExchangeRateServicePort;
import inscripcion.output.InscripcionRepositoryPort;
import inscripcion.usecase.ConfirmarPagoEnDivisaUseCase;
import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AdapterConfiguration {

    @Bean
    public ExchangeRateServicePort exchangeRateServicePort(
            @Value("${cotizaciones.api.base-url}") String apiBaseUrl) {
        return new ExchangeRateApiAdapter(RestClient.builder().build(), apiBaseUrl);
    }

    @Bean
    public CrearCursoUseCase crearCursoUseCase(CursoRepositoryPort cursos) {
        return new CrearCursoUseCase(cursos);
    }

    @Bean
    public PublicarCursoUseCase publicarCursoUseCase(CursoRepositoryPort cursos) {
        return new PublicarCursoUseCase(cursos);
    }

    @Bean
    public ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase(
            CursoRepositoryPort cursos,
            ExchangeRateServicePort cotizaciones) {
        return new ConsultarCotizacionCursoUseCase(cursos, cotizaciones);
    }

    @Bean
    public InscribirEstudianteMonedaExtranjeraUseCase inscribirEstudianteMonedaExtranjeraUseCase(
            CursoRepositoryPort cursos,
            InscripcionRepositoryPort inscripciones,
            ExchangeRateServicePort cotizaciones) {
        return new InscribirEstudianteMonedaExtranjeraUseCase(cursos, inscripciones, cotizaciones);
    }

    @Bean
    public ConfirmarPagoEnDivisaUseCase confirmarPagoEnDivisaUseCase(
            InscripcionRepositoryPort inscripciones,
            ExchangeRateServicePort cotizaciones) {
        return new ConfirmarPagoEnDivisaUseCase(inscripciones, cotizaciones);
    }
}
