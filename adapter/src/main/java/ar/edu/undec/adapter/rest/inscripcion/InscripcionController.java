package ar.edu.undec.adapter.rest.inscripcion;

import java.util.UUID;

import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos/{cursoId}/inscripciones/divisa")
public class InscripcionController {

    private final InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase;

    public InscripcionController(
            InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase) {
        this.inscribirUseCase = inscribirUseCase;
    }

    @PostMapping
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
}