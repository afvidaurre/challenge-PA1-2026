package divisa.exception;

public class CotizacionInvalidaException extends RuntimeException {
    public CotizacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}