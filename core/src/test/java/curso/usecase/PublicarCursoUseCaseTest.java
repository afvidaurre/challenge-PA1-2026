package curso.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import curso.exception.CursoNoEncontradoException;
import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import curso.output.CursoRepositoryPort;

class PublicarCursoUseCaseTest {
    private final LocalDate fechaInicio = LocalDate.now().plusDays(30);

    @Test
    void publicaYGuardaUnCursoExistenteEnBorrador() {
        Curso borrador = Curso.crear(
                "ENG-204",
                "Programacion avanzada",
                25,
                fechaInicio,
                new BigDecimal("300000.00"));
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        repositorio.cursos.put(borrador.getId(), borrador);
        PublicarCursoUseCase useCase = new PublicarCursoUseCase(repositorio);

        Curso publicado = useCase.ejecutar(borrador.getId());

        assertEquals(EstadoCurso.PUBLICADO, publicado.getEstado());
        assertEquals(borrador.getId(), publicado.getId());
        assertEquals(EstadoCurso.BORRADOR, borrador.getEstado());
        assertSame(publicado, repositorio.cursos.get(borrador.getId()));
    }

    @Test
    void lanzaCursoNoEncontradoCuandoElIdNoExiste() {
        RepositorioEnMemoria repositorio = new RepositorioEnMemoria();
        PublicarCursoUseCase useCase = new PublicarCursoUseCase(repositorio);

        assertThrows(
                CursoNoEncontradoException.class,
                () -> useCase.ejecutar(UUID.randomUUID()));
    }

    private static final class RepositorioEnMemoria implements CursoRepositoryPort {
        private final Map<UUID, Curso> cursos = new HashMap<>();

        @Override
        public boolean existePorCodigo(String codigo) {
            return cursos.values().stream()
                    .anyMatch(curso -> curso.getCodigo().equals(codigo));
        }

        @Override
        public Optional<Curso> buscarPorId(UUID id) {
            return Optional.ofNullable(cursos.get(id));
        }

        @Override
        public Curso guardar(Curso curso) {
            cursos.put(curso.getId(), curso);
            return curso;
        }
    }
}