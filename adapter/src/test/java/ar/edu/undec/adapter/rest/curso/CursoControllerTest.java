package ar.edu.undec.adapter.rest.curso;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import curso.exception.CodigoCursoDuplicadoException;
import curso.modelo.Curso;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(CursoController.class)
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearCursoUseCase crearCursoUseCase;

    @MockitoBean
    private PublicarCursoUseCase publicarCursoUseCase;

    @MockitoBean
    private ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase;

    @Test
    void crearCursoValidoDevuelve201() throws Exception {
        LocalDate fechaInicio = LocalDate.of(2027, 5, 15);
        BigDecimal arancel = new BigDecimal("150000.00");
        Curso cursoCreado = Curso.crear(
                "ENG-207",
                "Programacion avanzada",
                30,
                fechaInicio,
                arancel);

        when(crearCursoUseCase.ejecutar(
                eq("ENG-207"),
                eq("Programacion avanzada"),
                eq(30),
                eq(fechaInicio),
                eq(arancel)))
                .thenReturn(cursoCreado);

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "ENG-207",
                                  "titulo": "Programacion avanzada",
                                  "cupoMaximo": 30,
                                  "fechaInicio": "2027-05-15",
                                  "arancel": 150000.00
                                }
                                """))
                .andExpect(status().isCreated());

        verify(crearCursoUseCase).ejecutar(
                "ENG-207",
                "Programacion avanzada",
                30,
                fechaInicio,
                arancel);
    }

    @Test
    void crearCursoValidoDevuelve201YLocationConElId() throws Exception {
        LocalDate fechaInicio = LocalDate.of(2027, 5, 15);
        BigDecimal arancel = new BigDecimal("150000.00");
        Curso cursoCreado = Curso.crear(
                "ENG-209",
                "Programacion avanzada",
                30,
                fechaInicio,
                arancel);

        when(crearCursoUseCase.ejecutar(
                eq("ENG-209"),
                eq("Programacion avanzada"),
                eq(30),
                eq(fechaInicio),
                eq(arancel)))
                .thenReturn(cursoCreado);

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "codigo": "ENG-209",
                              "titulo": "Programacion avanzada",
                              "cupoMaximo": 30,
                              "fechaInicio": "2027-05-15",
                              "arancel": 150000.00
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.containsString(cursoCreado.getId().toString())));
    }

    @Test
    void codigoDuplicadoDevuelve409() throws Exception {
        when(crearCursoUseCase.ejecutar(
                eq("ENG-210"),
                eq("Programacion avanzada"),
                eq(30),
                eq(LocalDate.of(2027, 5, 15)),
                eq(new BigDecimal("150000.00"))))
                .thenThrow(new CodigoCursoDuplicadoException("ENG-210"));

        mockMvc.perform(post("/api/cursos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "ENG-210",
                                  "titulo": "Programacion avanzada",
                                  "cupoMaximo": 30,
                                  "fechaInicio": "2027-05-15",
                                  "arancel": 150000.00
                                }
                                """))
                .andExpect(status().isConflict());
    }
}

