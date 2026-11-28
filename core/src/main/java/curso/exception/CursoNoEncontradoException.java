package curso.exception;

import java.util.UUID;

public class CursoNoEncontradoException extends RuntimeException {
    public CursoNoEncontradoException(UUID cursoId) {
        super("No existe un curso con el ID: " + cursoId);
    }
}