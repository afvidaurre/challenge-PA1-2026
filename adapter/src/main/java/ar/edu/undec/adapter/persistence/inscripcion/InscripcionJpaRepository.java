package ar.edu.undec.adapter.persistence.inscripcion;

import java.util.Collection;
import java.util.UUID;

import inscripcion.modelo.EstadoInscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscripcionJpaRepository
        extends JpaRepository<InscripcionEntity, UUID> {

    long countByCurso_IdAndEstadoIn(
            UUID cursoId,
            Collection<EstadoInscripcion> estados);
}
