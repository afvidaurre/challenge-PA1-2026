package inscripcion.output;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;

public interface InscripcionRepositoryPort {
    Optional<Inscripcion> buscarPorId(UUID inscripcionId);

    long contarPorCursoYEstados(UUID cursoId, Set<EstadoInscripcion> estados);

    Inscripcion guardar(Inscripcion inscripcion);
}
