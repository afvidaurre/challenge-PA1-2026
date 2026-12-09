package inscripcion.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import divisa.modelo.Moneda;

class InscripcionTest {
    private final LocalDate fechaInicioCurso = LocalDate.of(2027, 3, 1);
    private final LocalDateTime fechaInscripcion = LocalDateTime.of(2026, 11, 29, 10, 0);

    @Test
    void creaInscripcionPendienteSinMontoAbonado() {
        Curso curso = cursoPublicado();

        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Estudiante Ejemplo",
                fechaInscripcion,
                Moneda.USD);

        assertNotNull(inscripcion.getId());
        assertSame(curso, inscripcion.getCurso());
        assertEquals("estudiante@example.com", inscripcion.getEstudianteEmail());
        assertEquals("Estudiante Ejemplo", inscripcion.getEstudianteNombre());
        assertEquals(fechaInscripcion, inscripcion.getFechaInscripcion());
        assertEquals(EstadoInscripcion.PENDIENTE_PAGO, inscripcion.getEstado());
        assertEquals(BigDecimal.ZERO, inscripcion.getMontoAbonado());
        assertEquals(Moneda.USD, inscripcion.getMonedaPago());
    }

    @Test
    void rechazaInscripcionEnCursoQueNoEstaPublicado() {
        Curso cursoBorrador = Curso.crear(
                "ENG-301",
                "Programacion avanzada",
                20,
                fechaInicioCurso,
                new BigDecimal("250000.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> Inscripcion.crear(
                        cursoBorrador,
                        "estudiante@example.com",
                        "Estudiante Ejemplo",
                        fechaInscripcion,
                        Moneda.USD));
    }

    @Test
    void reconstruyeInscripcionConservandoIdentidadEstadoYPago() {
        UUID id = UUID.randomUUID();
        Curso curso = cursoPublicado();
        BigDecimal montoAbonado = new BigDecimal("250000.00");

        Inscripcion reconstruida = Inscripcion.reconstruir(
                id,
                curso,
                "estudiante@example.com",
                "Estudiante Ejemplo",
                fechaInscripcion,
                EstadoInscripcion.CONFIRMADA,
                montoAbonado,
                Moneda.USD);

        assertEquals(id, reconstruida.getId());
        assertSame(curso, reconstruida.getCurso());
        assertEquals("estudiante@example.com", reconstruida.getEstudianteEmail());
        assertEquals("Estudiante Ejemplo", reconstruida.getEstudianteNombre());
        assertEquals(fechaInscripcion, reconstruida.getFechaInscripcion());
        assertEquals(EstadoInscripcion.CONFIRMADA, reconstruida.getEstado());
        assertEquals(montoAbonado, reconstruida.getMontoAbonado());
        assertEquals(Moneda.USD, reconstruida.getMonedaPago());
    }

    private Curso cursoPublicado() {
        return Curso.crear(
                "ENG-302",
                "Programacion avanzada",
                20,
                fechaInicioCurso,
                new BigDecimal("250000.00"))
                .publicar();
    }
}
