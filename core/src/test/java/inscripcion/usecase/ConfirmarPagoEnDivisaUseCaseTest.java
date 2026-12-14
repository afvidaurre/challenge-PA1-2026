package inscripcion.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import curso.modelo.Curso;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;

class ConfirmarPagoEnDivisaUseCaseTest {
    @Test
    void confirmaInscripcionCuandoPagoConvertidoCubreElArancel() {
        Curso curso = crearCursoPublicado();
        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Estudiante Ejemplo",
                LocalDateTime.now(),
                Moneda.USD);

        RepositorioInscripcionesFake inscripciones =
                new RepositorioInscripcionesFake(inscripcion);
        ServicioCotizacionFake cotizaciones =
                new ServicioCotizacionFake(new BigDecimal("1000.00"));

        ConfirmarPagoEnDivisaUseCase useCase =
                new ConfirmarPagoEnDivisaUseCase(inscripciones, cotizaciones);

        Inscripcion resultado = useCase.ejecutar(
                inscripcion.getId(),
                new BigDecimal("250.00"));

        assertEquals(EstadoInscripcion.CONFIRMADA, resultado.getEstado());
        assertEquals(new BigDecimal("250000.00"), resultado.getMontoAbonado());
        assertSame(resultado, inscripciones.guardada);
        assertEquals("USD", cotizaciones.origenConsultado);
        assertEquals("ARS", cotizaciones.destinoConsultado);
    }


    @Test
    void rechazaPagoConvertidoQueNoCubreElArancel() {
        Curso curso = crearCursoPublicado();
        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Estudiante Ejemplo",
                LocalDateTime.now(),
                Moneda.USD);

        RepositorioInscripcionesFake inscripciones =
                new RepositorioInscripcionesFake(inscripcion);
        ServicioCotizacionFake cotizaciones =
                new ServicioCotizacionFake(new BigDecimal("1000.00"));

        ConfirmarPagoEnDivisaUseCase useCase =
                new ConfirmarPagoEnDivisaUseCase(inscripciones, cotizaciones);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.ejecutar(inscripcion.getId(), new BigDecimal("249.00")));

        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, inscripcion.getEstado());
        assertNull(inscripciones.guardada);
    }

    @Test
    void propagaFalloDelServicioDeCotizacionesSinGuardarPago() {
        Curso curso = crearCursoPublicado();
        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Estudiante Ejemplo",
                LocalDateTime.now(),
                Moneda.USD);

        RepositorioInscripcionesFake inscripciones =
                new RepositorioInscripcionesFake(inscripcion);
        RuntimeException timeout = new RuntimeException("timeout simulado");
        ExchangeRateServicePort cotizaciones = (origen, destino) -> {
            throw timeout;
        };

        ConfirmarPagoEnDivisaUseCase useCase =
                new ConfirmarPagoEnDivisaUseCase(inscripciones, cotizaciones);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> useCase.ejecutar(
                        inscripcion.getId(),
                        new BigDecimal("250.00")));

        assertSame(timeout, excepcion);
        assertNull(inscripciones.guardada);
        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, inscripcion.getEstado());
    }

    private Curso crearCursoPublicado() {
        return Curso.crear(
                "ENG-403",
                "Programacion avanzada",
                10,
                LocalDate.now().plusDays(30),
                new BigDecimal("250000.00"))
                .publicar();
    }

    private static final class RepositorioInscripcionesFake implements InscripcionRepositoryPort {
        private final Inscripcion existente;
        private Inscripcion guardada;

        private RepositorioInscripcionesFake(Inscripcion existente) {
            this.existente = existente;
        }

        @Override
        public Optional<Inscripcion> buscarPorId(UUID id) {
            return existente.getId().equals(id)
                    ? Optional.of(existente)
                    : Optional.empty();
        }

        @Override
        public long contarPorCursoYEstados(
                UUID cursoId,
                java.util.Set<EstadoInscripcion> estados) {
            return 0;
        }

        @Override
        public Inscripcion guardar(Inscripcion inscripcion) {
            guardada = inscripcion;
            return inscripcion;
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


