package ar.edu.undec.adapter.persistence.inscripcion;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import ar.edu.undec.adapter.persistence.curso.CursoEntity;
import ar.edu.undec.adapter.persistence.curso.CursoJpaRepository;
import curso.exception.CursoNoEncontradoException;
import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;
import org.springframework.stereotype.Repository;

@Repository
public class InscripcionJpaRepositoryAdapter implements InscripcionRepositoryPort {

    private final InscripcionJpaRepository inscripciones;
    private final CursoJpaRepository cursosJpa;
    private final CursoRepositoryPort cursos;

    public InscripcionJpaRepositoryAdapter(
            InscripcionJpaRepository inscripciones,
            CursoJpaRepository cursosJpa,
            CursoRepositoryPort cursos) {
        this.inscripciones = inscripciones;
        this.cursosJpa = cursosJpa;
        this.cursos = cursos;
    }

    @Override
    public Optional<Inscripcion> buscarPorId(UUID inscripcionId) {
        return inscripciones.findById(inscripcionId)
                .map(entidad -> {
                    UUID cursoId = entidad.getCursoId();
                    Curso curso = cursos.buscarPorId(cursoId)
                            .orElseThrow(() -> new CursoNoEncontradoException(cursoId));
                    return entidad.aDominio(curso);
                });
    }

    @Override
    public long contarPorCursoYEstados(UUID cursoId, Set<EstadoInscripcion> estados) {
        return inscripciones.countByCurso_IdAndEstadoIn(cursoId, estados);
    }

    @Override
    public Inscripcion guardar(Inscripcion inscripcion) {
        UUID cursoId = inscripcion.getCurso().getId();
        CursoEntity curso = cursosJpa.findById(cursoId)
                .orElseThrow(() -> new CursoNoEncontradoException(cursoId));

        InscripcionEntity entidad = InscripcionEntity.desdeDominio(inscripcion, curso);
        InscripcionEntity guardada = inscripciones.save(entidad);

        return guardada.aDominio(inscripcion.getCurso());
    }
}
