package curso.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsultarCotizacionCursoUseCaseTest {
    @Test
    void calculaElPrecioDelCursoEnLaMonedaSolicitada() {
        Curso curso = crearCursoPublicado();
        RepositorioCursosFake cursos = new RepositorioCursosFake(curso);
        ServicioCotizacionFake cotizaciones =
                new ServicioCotizacionFake(new BigDecimal("1000.00"));

        ConsultarCotizacionCursoUseCase useCase =
                new ConsultarCotizacionCursoUseCase(cursos, cotizaciones);

        BigDecimal precio = useCase.ejecutar(curso.getId(), Moneda.USD);

        assertEquals(new BigDecimal("250.00"), precio);
        assertEquals("USD", cotizaciones.origenConsultado);
        assertEquals("ARS", cotizaciones.destinoConsultado);
    }

    @Test
    void propagaFalloDelServicioDeCotizaciones() {
        Curso curso = crearCursoPublicado();
        RepositorioCursosFake cursos = new RepositorioCursosFake(curso);

        RuntimeException timeout = new RuntimeException("timeout simulado");
        ExchangeRateServicePort cotizaciones = (origen, destino) -> {
            throw timeout;
        };

        ConsultarCotizacionCursoUseCase useCase =
                new ConsultarCotizacionCursoUseCase(cursos, cotizaciones);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> useCase.ejecutar(curso.getId(), Moneda.USD));

        assertSame(timeout, excepcion);
    }

    private Curso crearCursoPublicado() {
        return Curso.crear(
                "ENG-405",
                "Programacion avanzada",
                10,
                LocalDate.now().plusDays(30),
                new BigDecimal("250000.00"))
                .publicar();
    }

    private static final class RepositorioCursosFake implements CursoRepositoryPort {
        private final Curso curso;

        private RepositorioCursosFake(Curso curso) {
            this.curso = curso;
        }

        @Override
        public boolean existePorCodigo(String codigo) {
            return curso.getCodigo().equals(codigo);
        }

        @Override
        public Optional<Curso> buscarPorId(UUID id) {
            return curso.getId().equals(id)
                    ? Optional.of(curso)
                    : Optional.empty();
        }

        @Override
        public Curso guardar(Curso curso) {
            return curso;
        }
    }

    private static final class ServicioCotizacionFake implements ExchangeRateServicePort {
        private final BigDecimal tasa;
        private String origenConsultado;
        private String destinoConsultado;

        private ServicioCotizacionFake(BigDecimal tasa) {
            this.tasa = tasa;
        }

        @Override
        public BigDecimal obtenerTasaCambio(String monedaOrigen, String monedaDestino) {
            origenConsultado = monedaOrigen;
            destinoConsultado = monedaDestino;
            return tasa;
        }
    }
}

