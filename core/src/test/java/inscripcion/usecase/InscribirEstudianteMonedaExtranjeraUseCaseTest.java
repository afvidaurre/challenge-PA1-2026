package inscripcion.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import curso.output.CursoRepositoryPort;
import divisa.modelo.Cotizacion;
import divisa.modelo.Moneda;
import divisa.output.ExchangeRateServicePort;
import inscripcion.exception.CupoCursoCompletoException;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;

class InscribirEstudianteMonedaExtranjeraUseCaseTest {
    @Test
    void inscribeEnCursoPublicadoYCalculaElArancelEnLaMonedaElegida() {
        Curso curso = crearCursoPublicado("ENG-401", 20);
        RepositorioCursosFake cursos = new RepositorioCursosFake(curso);
        RepositorioInscripcionesFake inscripciones = new RepositorioInscripcionesFake();
        inscripciones.setOcupadas(EstadoInscripcion.PENDIENTE_PAGO, 2);
        inscripciones.setOcupadas(EstadoInscripcion.CONFIRMADA, 3);
        inscripciones.setOcupadas(EstadoInscripcion.CANCELADA, 50);
        ServicioCotizacionFake cotizaciones = new ServicioCotizacionFake(cotizacionUsdArs("1000.00"));

        InscribirEstudianteMonedaExtranjeraUseCase useCase =
                new InscribirEstudianteMonedaExtranjeraUseCase(cursos, inscripciones, cotizaciones);

        ResultadoInscripcionEnDivisa resultado = useCase.ejecutar(
                curso.getId(),
                "estudiante@example.com",
                "Estudiante Ejemplo",
                Moneda.USD);

        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, resultado.getInscripcion().getEstado());
        assertEquals(BigDecimal.ZERO, resultado.getInscripcion().getMontoAbonado());
        assertEquals(Moneda.USD, resultado.getInscripcion().getMonedaPago());
        assertEquals(new BigDecimal("250.00"), resultado.getMontoRequeridoEnDivisa());
        assertSame(resultado.getInscripcion(), inscripciones.guardada);
        assertEquals(Moneda.USD, cotizaciones.origenConsultado);
        assertEquals(Moneda.ARS, cotizaciones.destinoConsultado);
        assertEquals(Set.of(
                EstadoInscripcion.PENDIENTE_PAGO,
                EstadoInscripcion.CONFIRMADA), inscripciones.estadosContados);
    }

    @Test
    void rechazaLaInscripcionCuandoNoQuedanCupos() {
        Curso curso = crearCursoPublicado("ENG-402", 10);
        RepositorioCursosFake cursos = new RepositorioCursosFake(curso);
        RepositorioInscripcionesFake inscripciones = new RepositorioInscripcionesFake();
        inscripciones.setOcupadas(EstadoInscripcion.PENDIENTE_PAGO, 4);
        inscripciones.setOcupadas(EstadoInscripcion.CONFIRMADA, 6);
        inscripciones.setOcupadas(EstadoInscripcion.CANCELADA, 20);
        ServicioCotizacionFake cotizaciones = new ServicioCotizacionFake(cotizacionUsdArs("1000.00"));

        InscribirEstudianteMonedaExtranjeraUseCase useCase =
                new InscribirEstudianteMonedaExtranjeraUseCase(cursos, inscripciones, cotizaciones);

        assertThrows(
                CupoCursoCompletoException.class,
                () -> useCase.ejecutar(
                        curso.getId(),
                        "estudiante@example.com",
                        "Estudiante Ejemplo",
                        Moneda.USD));

        assertNull(inscripciones.guardada);
    }

    private Curso crearCursoPublicado(String codigo, int cupoMaximo) {
        return Curso.crear(
                codigo,
                "Programacion avanzada",
                cupoMaximo,
                LocalDate.now().plusDays(30),
                new BigDecimal("250000.00"))
                .publicar();
    }

    private Cotizacion cotizacionUsdArs(String tasa) {
        Instant ahora = Instant.now();
        return Cotizacion.crear(
                Moneda.USD,
                Moneda.ARS,
                new BigDecimal(tasa),
                ahora.minusSeconds(60),
                ahora.plusSeconds(3600));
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
            return curso.getId().equals(id) ? Optional.of(curso) : Optional.empty();
        }

        @Override
        public Curso guardar(Curso curso) {
            return curso;
        }
    }

    private static final class RepositorioInscripcionesFake implements InscripcionRepositoryPort {
        private final Map<EstadoInscripcion, Long> ocupadasPorEstado =
                new EnumMap<>(EstadoInscripcion.class);
        private Set<EstadoInscripcion> estadosContados = Set.of();
        private Inscripcion guardada;

        private void setOcupadas(EstadoInscripcion estado, long cantidad) {
            ocupadasPorEstado.put(estado, cantidad);
        }

        @Override
        public long contarPorCursoYEstados(UUID cursoId, Set<EstadoInscripcion> estados) {
            estadosContados = Set.copyOf(estados);
            return estados.stream()
                    .mapToLong(estado -> ocupadasPorEstado.getOrDefault(estado, 0L))
                    .sum();
        }

        @Override
        public Inscripcion guardar(Inscripcion inscripcion) {
            guardada = inscripcion;
            return inscripcion;
        }
    }

    private static final class ServicioCotizacionFake implements ExchangeRateServicePort {
        private final Cotizacion cotizacion;
        private Moneda origenConsultado;
        private Moneda destinoConsultado;

        private ServicioCotizacionFake(Cotizacion cotizacion) {
            this.cotizacion = cotizacion;
        }

        @Override
        public Cotizacion obtenerCotizacion(Moneda origen, Moneda destino) {
            origenConsultado = origen;
            destinoConsultado = destino;
            return cotizacion;
        }
    }
}