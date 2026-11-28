package curso.usecase;

import java.math.BigDecimal;
import java.time.LocalDate;

import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;

public class CrearCursoUseCase {
    private final CursoRepositoryPort cursoRepository;

    public CrearCursoUseCase(CursoRepositoryPort cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public Curso ejecutar(
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            BigDecimal arancel) {

        Curso curso = Curso.crear(codigo, titulo, cupoMaximo, fechaInicio, arancel);

        if (cursoRepository.existePorCodigo(curso.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un curso con ese código");
        }

        return cursoRepository.guardar(curso);
    }
}