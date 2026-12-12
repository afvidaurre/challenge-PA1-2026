package ar.edu.undec.adapter.rest.curso;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import curso.usecase.ConsultarCotizacionCursoUseCase;
import curso.usecase.CrearCursoUseCase;
import curso.usecase.PublicarCursoUseCase;
import ar.edu.undec.adapter.exchange.ServicioCotizacionNoDisponibleException;
import divisa.modelo.Moneda;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CursoController.class)
class ConsultarPrecioCursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearCursoUseCase crearCursoUseCase;

    @MockitoBean
    private PublicarCursoUseCase publicarCursoUseCase;

    @MockitoBean
    private ConsultarCotizacionCursoUseCase consultarCotizacionCursoUseCase;

    @Test
    void consultarPrecioEnDivisaDevuelve200YElImporte() throws Exception {
        UUID cursoId = UUID.randomUUID();
        BigDecimal precioEnDolares = new BigDecimal("150.00");

        when(consultarCotizacionCursoUseCase.ejecutar(cursoId, Moneda.USD))
                .thenReturn(precioEnDolares);

        mockMvc.perform(get("/api/cursos/{cursoId}/precio", cursoId)
                        .param("moneda", "USD"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(150.0));

        verify(consultarCotizacionCursoUseCase).ejecutar(cursoId, Moneda.USD);
    }

    @Test
    void servicioDeCotizacionNoDisponibleDevuelve503() throws Exception {
        UUID cursoId = UUID.randomUUID();

        when(consultarCotizacionCursoUseCase.ejecutar(cursoId, Moneda.USD))
                .thenThrow(new ServicioCotizacionNoDisponibleException(
                        "Servicio externo no disponible",
                        new RuntimeException()));

        mockMvc.perform(get("/api/cursos/{cursoId}/precio", cursoId)
                        .param("moneda", "USD"))
                .andExpect(status().isServiceUnavailable());
    }
}

