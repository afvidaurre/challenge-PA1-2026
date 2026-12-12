package ar.edu.undec.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.undec.adapter.exchange.ExchangeRateApiAdapter;
import curso.output.CursoRepositoryPort;
import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import divisa.output.ExchangeRateServicePort;
import inscripcion.output.InscripcionRepositoryPort;
import inscripcion.usecase.ConfirmarPagoEnDivisaUseCase;
import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(properties = "cotizaciones.api.base-url=https://cotizaciones.test")
class AdapterApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void registraLosPuertosYCasosDeUsoEnElContexto() {
        assertThat(context.getBean(CursoRepositoryPort.class)).isNotNull();
        assertThat(context.getBean(InscripcionRepositoryPort.class)).isNotNull();
        assertThat(context.getBean(ExchangeRateServicePort.class))
                .isInstanceOf(ExchangeRateApiAdapter.class);

        assertThat(context.getBean(CrearCursoUseCase.class)).isNotNull();
        assertThat(context.getBean(PublicarCursoUseCase.class)).isNotNull();
        assertThat(context.getBean(ConsultarCotizacionCursoUseCase.class)).isNotNull();
        assertThat(context.getBean(InscribirEstudianteMonedaExtranjeraUseCase.class)).isNotNull();
        assertThat(context.getBean(ConfirmarPagoEnDivisaUseCase.class)).isNotNull();
    }
}
