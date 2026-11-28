package curso.exception;

public class CodigoCursoDuplicadoException extends IllegalArgumentException {
    public CodigoCursoDuplicadoException(String codigo) {
        super("Ya existe un curso con el código: " + codigo);
    }
}