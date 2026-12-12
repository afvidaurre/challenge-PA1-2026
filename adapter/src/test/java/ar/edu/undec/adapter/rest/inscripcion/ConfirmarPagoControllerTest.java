package ar.edu.undec.adapter.rest.inscripcion;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InscripcionController.class)
class ConfirmarPagoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InscribirEstudianteMonedaExtranjeraUseCase inscribirUseCase;

    @MockitoBean
    private ConfirmarPagoEnDivisaUseCase confirmarPagoUseCase;

    @Test
    void confirmarPagoEnDivisaDevuelve200() throws Exception {
        UUID inscripcionId = UUID.randomUUID();
        BigDecimal montoPagadoEnDivisa = new BigDecimal("100.00");

        Curso curso = Curso.crear(
                "ENG-210",
                "Programacion avanzada",
                20,
                LocalDate.of(2027, 5, 15),
                new BigDecimal("100000.00"))
                .publicar();

        Inscripcion pendiente = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Ana Perez",
                LocalDateTime.of(2027, 5, 1, 10, 0),
                Moneda.USD);
        Inscripcion confirmada = pendiente.confirmarPagoEnDivisa(
                montoPagadoEnDivisa,
                new BigDecimal("1000.00"));

        when(confirmarPagoUseCase.ejecutar(
                eq(inscripcionId),
                eq(montoPagadoEnDivisa)))
                .thenReturn(confirmada);

        mockMvc.perform(post(
                        "/api/inscripciones/{id}/pago-divisa",
                        inscripcionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "montoPagadoEnDivisa": 100.00
                                }
                                """))
                .andExpect(status().isOk());

        verify(confirmarPagoUseCase).ejecutar(
                inscripcionId,
                montoPagadoEnDivisa);
    }
}
