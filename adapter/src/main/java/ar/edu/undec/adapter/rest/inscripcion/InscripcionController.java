package ar.edu.undec.adapter.rest.inscripcion;

import java.util.UUID;

import inscripcion.usecase.ConfirmarPagoEnDivisaUseCase;
import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class InscripcionController {

    private final InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase;
    private final ConfirmarPagoEnDivisaUseCase confirmarPagoUseCase;

    public InscripcionController(
            InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase,
            ConfirmarPagoEnDivisaUseCase confirmarPagoUseCase) {
        this.inscribirUseCase = inscribirUseCase;
        this.confirmarPagoUseCase = confirmarPagoUseCase;
    }

    @PostMapping("/cursos/{cursoId}/inscripciones/divisa")
    public ResponseEntity<Void> inscribir(
            @PathVariable("cursoId") UUID cursoId,
            @RequestBody InscripcionDivisaRequest request) {

        inscribirUseCase.ejecutar(
                cursoId,
                request.estudianteEmail(),
                request.estudianteNombre(),
                request.monedaPago());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/inscripciones/{id}/pago-divisa")
    public ResponseEntity<Void> confirmarPago(
            @PathVariable("id") UUID inscripcionId,
            @RequestBody ConfirmarPagoRequest request) {

        confirmarPagoUseCase.ejecutar(
                inscripcionId,
                request.montoPagadoEnDivisa());

        return ResponseEntity.ok().build();
    }
}
