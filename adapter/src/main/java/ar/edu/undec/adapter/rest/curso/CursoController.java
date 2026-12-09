package ar.edu.undec.adapter.rest.curso;

import curso.usecase.CrearCursoUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CrearCursoUseCase crearCursoUseCase;

    public CursoController(CrearCursoUseCase crearCursoUseCase) {
        this.crearCursoUseCase = crearCursoUseCase;
    }

    @PostMapping
    public ResponseEntity<Void> crearCurso(@RequestBody CrearCursoRequest request) {
        crearCursoUseCase.ejecutar(
                request.codigo(),
                request.titulo(),
                request.cupoMaximo(),
                request.fechaInicio(),
                request.arancel());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
