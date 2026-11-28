package curso.usecase;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;

class CrearCursoUseCaseTest {
    private final LocalDate fechaInicio = LocalDate.now().plusDays(30);

    @Test
    void persisteCursoCuandoElCodigoEstaDisponible() {
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        CrearCursoUseCase useCase = new CrearCursoUseCase(repositorio);

        Curso creado = useCase.ejecutar("ENG-202", "Introduccion a Java", 20, fechaInicio, new BigDecimal("250000.00"));

        assertEquals(1, repositorio.guardados.size());
        assertSame(creado, repositorio.guardados.get(0));
    }

    @Test
    void rechazaCodigoDuplicadoSinPersistir() {
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        repositorio.codigosExistentes.add("ENG-202");
        CrearCursoUseCase useCase = new CrearCursoUseCase(repositorio);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.ejecutar("ENG-202", "Introduccion a Java", 20, fechaInicio, new BigDecimal("250000.00")));
        assertTrue(repositorio.guardados.isEmpty());
    }

    private static final class RepositorioEnMemoria implements CursoRepositoryPort {
        private final List<String> codigosExistentes = new ArrayList<>();
        private final List<Curso> guardados = new ArrayList<>();

        @Override
        public boolean existePorCodigo(String codigo) {
            return codigosExistentes.contains(codigo);
        }

        @Override
        public java.util.Optional<Curso> buscarPorId(java.util.UUID id) {
            return guardados.stream()
                    .filter(curso -> curso.getId().equals(id))
                    .findFirst();
        }
        @Override
        public Curso guardar(Curso curso) {
            guardados.add(curso);
            return curso;
        }
    }
}
