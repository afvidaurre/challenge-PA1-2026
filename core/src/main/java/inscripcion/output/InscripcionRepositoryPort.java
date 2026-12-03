package inscripcion.output;

import java.util.Set;
import java.util.UUID;

import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;

public interface InscripcionRepositoryPort {
    long contarPorCursoYEstados(UUID cursoId, Set<EstadoInscripcion> estados);

    Inscripcion guardar(Inscripcion inscripcion);
}
