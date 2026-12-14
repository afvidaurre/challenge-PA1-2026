package ar.edu.undec.adapter.rest;

import ar.edu.undec.adapter.exchange.ServicioCotizacionNoDisponibleException;
import curso.exception.CodigoCursoDuplicadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ServicioCotizacionNoDisponibleException.class)
    public ResponseEntity<Void> manejarServicioCotizacionNoDisponible(
            ServicioCotizacionNoDisponibleException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    @ExceptionHandler(CodigoCursoDuplicadoException.class)
    public ResponseEntity<Void> manejarCodigoCursoDuplicado(
            CodigoCursoDuplicadoException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
