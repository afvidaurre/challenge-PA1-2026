package ar.edu.undec.adapter.rest.curso;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import curso.modelo.Curso;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CursoController.class)
class PublicarCursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearCursoUseCase crearCursoUseCase;

    @MockitoBean
    private PublicarCursoUseCase publicarCursoUseCase;

    @MockitoBean
    private ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase;

    @Test
    void publicarCursoDevuelve200() throws Exception {
        UUID cursoId = UUID.randomUUID();

        Curso cursoPublicado = Curso.crear(
                        "ENG-208",
                        "Programacion avanzada",
                        30,
                        LocalDate.of(2027, 5, 15),
                        new BigDecimal("150000.00"))
                .publicar();

        when(publicarCursoUseCase.ejecutar(cursoId))
                .thenReturn(cursoPublicado);

        mockMvc.perform(put("/api/cursos/{id}/publicar", cursoId))
                .andExpect(status().isOk());

        verify(publicarCursoUseCase).ejecutar(cursoId);
    }
}
