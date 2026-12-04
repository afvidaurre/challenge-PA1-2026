package inscripcion.usecase;

import java.math.BigDecimal;

import inscripcion.modelo.Inscripcion;

public final class ResultadoInscripcionEnDivisa {
    private final Inscripcion inscripcion;
    private final BigDecimal montoRequeridoEnDivisa;

    public ResultadoInscripcionEnDivisa(
            Inscripcion inscripcion,
            BigDecimal montoRequeridoEnDivisa) {
        this.inscripcion = inscripcion;
        this.montoRequeridoEnDivisa = montoRequeridoEnDivisa;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public BigDecimal getMontoRequeridoEnDivisa() {
        return montoRequeridoEnDivisa;
    }
}
