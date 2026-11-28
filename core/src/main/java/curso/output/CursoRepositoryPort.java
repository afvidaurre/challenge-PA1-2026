package curso.output;

import curso.modelo.Curso;

public interface CursoRepositoryPort {
    boolean existePorCodigo(String codigo);

    Curso guardar(Curso curso);
}