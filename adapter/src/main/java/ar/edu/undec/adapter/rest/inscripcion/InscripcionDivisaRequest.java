package ar.edu.undec.adapter.rest.inscripcion;

import divisa.modelo.Moneda;

public record InscripcionDivisaRequest(
        String estudianteEmail,
        String estudianteNombre,
        Moneda monedaPago) {
}