package curso.output;

import java.util.Optional;
import java.util.UUID;

import curso.modelo.Curso;

public interface CursoRepositoryPort {
    boolean existePorCodigo(String codigo);

    Optional<Curso> buscarPorId(UUID id);

    Curso guardar(Curso curso);
}