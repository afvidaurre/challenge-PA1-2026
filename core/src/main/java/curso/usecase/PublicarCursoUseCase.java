package curso.usecase;

import java.util.UUID;

import curso.exception.CursoNoEncontradoException;
import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;

public class PublicarCursoUseCase {
    private final CursoRepositoryPort cursoRepository;

    public PublicarCursoUseCase(CursoRepositoryPort cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public Curso ejecutar(UUID cursoId) {
        Curso curso = cursoRepository.buscarPorId(cursoId)
                .orElseThrow(() -> new CursoNoEncontradoException(cursoId));
        Curso cursoPublicado = curso.publicar();
        return cursoRepository.guardar(cursoPublicado);
    }
}