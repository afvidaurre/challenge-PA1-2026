package ar.edu.undec.adapter.rest.curso;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CrearCursoRequest(
        String codigo,
        String titulo,
        Integer cupoMaximo,
        LocalDate fechaInicio,
        BigDecimal arancel) {
}