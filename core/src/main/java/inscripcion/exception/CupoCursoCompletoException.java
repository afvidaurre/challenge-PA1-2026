package inscripcion.exception;

import java.util.UUID;

public class CupoCursoCompletoException extends RuntimeException {
    public CupoCursoCompletoException(UUID cursoId) {
        super("El curso con ID " + cursoId + " no tiene cupos disponibles");
    }
}
