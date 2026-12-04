package inscripcion.exception;

import java.util.UUID;

public class InscripcionNoEncontradaException extends RuntimeException {
    public InscripcionNoEncontradaException(UUID inscripcionId) {
        super("No existe una inscripción con el ID: " + inscripcionId);
    }
}
