package ar.edu.undec.adapter.rest.inscripcion;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import curso.modelo.Curso;
import divisa.modelo.Moneda;
import inscripcion.modelo.Inscripcion;
import inscripcion.usecase.ConfirmarPagoEnDivisaUseCase;
import inscripcion.usecase.InscribirEstudianteMonedaExtranjeraUseCase;
import inscripcion.usecase.ResultadoInscripcionEnDivisa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InscripcionController.class)
class InscripcionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase;

    @MockitoBean
    private ConfirmarPagoEnDivisaUseCase confirmarPagoUseCase;

    @Test
    void inscribirEnDivisaDevuelve201() throws Exception {
        UUID cursoId = UUID.randomUUID();
        String email = "estudiante@example.com";
        String nombre = "Ana Perez";

        Curso curso = Curso.crear(
                        "ENG-209",
                        "Programacion avanzada",
                        30,
                        LocalDate.of(2027, 5, 15),
                        new BigDecimal("150000.00"))
                .publicar();

        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                email,
                nombre,
                LocalDateTime.of(2027, 5, 1, 10, 0),
                Moneda.USD);

        ResultadoInscripcionEnDivisa resultado =
                new ResultadoInscripcionEnDivisa(
                        inscripcion,
                        new BigDecimal("100.00"));

        when(inscribirUseCase.ejecutar(
                eq(cursoId),
                eq(email),
                eq(nombre),
                eq(Moneda.USD)))
                .thenReturn(resultado);

        mockMvc.perform(post(
                        "/api/cursos/{cursoId}/inscripciones/divisa",
                        cursoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "estudianteEmail": "estudiante@example.com",
                                  "estudianteNombre": "Ana Perez",
                                  "monedaPago": "USD"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        org.hamcrest.Matchers.containsString(inscripcion.getId().toString())));

        verify(inscribirUseCase).ejecutar(
                cursoId,
                email,
                nombre,
                Moneda.USD);
    }
}
