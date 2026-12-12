package ar.edu.undec.adapter.rest.curso;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;

import curso.modelo.Curso;
import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import divisa.modelo.Moneda;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CrearCursoUseCase crearCursoUseCase;
    private final PublicarCursoUseCase publicarCursoUseCase;
    private final ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase;

    public CursoController(
            CrearCursoUseCase crearCursoUseCase,
            PublicarCursoUseCase publicarCursoUseCase,
            ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase) {
        this.crearCursoUseCase = crearCursoUseCase;
        this.publicarCursoUseCase = publicarCursoUseCase;
        this.consultarCotizacionCursoUseCase = consultarCotizacionCursoUseCase;
    }

    @PostMapping
    public ResponseEntity<Void> crearCurso(@RequestBody CrearCursoRequest request) {
        Curso cursoCreado = crearCursoUseCase.ejecutar(
                request.codigo(),
                request.titulo(),
                request.cupoMaximo(),
                request.fechaInicio(),
                request.arancel());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cursoCreado.getId())
                .toUri();

        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}/publicar")
    public ResponseEntity<Void> publicarCurso(@PathVariable("id") UUID id) {
        publicarCursoUseCase.ejecutar(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{cursoId}/precio")
    public ResponseEntity<BigDecimal> consultarPrecio(
            @PathVariable("cursoId") UUID cursoId,
            @RequestParam("moneda") Moneda moneda) {
        return ResponseEntity.ok(
                consultarCotizacionCursoUseCase.ejecutar(cursoId, moneda));
    }
}
