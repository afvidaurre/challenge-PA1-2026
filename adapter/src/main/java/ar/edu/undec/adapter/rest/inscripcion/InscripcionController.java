package ar.edu.undec.adapter.rest.inscripcion;

import java.net.URI;
import java.util.UUID;

import inscripcion.usecase.ConfirmarPagoEnDivisaUseCase;
import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import inscripcion.usecase.ResultadoInscripcionEnDivisa;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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

        ResultadoInscripcionEnDivisa resultado = inscribirUseCase.ejecutar(
                cursoId,
                request.estudianteEmail(),
                request.estudianteNombre(),
                request.monedaPago());

        UUID inscripcionId = resultado.getInscripcion().getId();
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/inscripciones/{id}")
                .buildAndExpand(inscripcionId)
                .toUri();

        return ResponseEntity.created(location).build();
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


