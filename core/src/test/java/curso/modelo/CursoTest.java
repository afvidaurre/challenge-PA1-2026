package curso.modelo;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class CursoTest {
    private final LocalDate fechaInicio = LocalDate.now().plusDays(30);

    @Test
    void crearCursoValidoLoDejaEnBorrador() {
        Curso curso = Curso.crear("ENG-202", "Introduccion a Java", 20, fechaInicio, new BigDecimal("250000.00"));

        assertNotNull(curso.getId());
        assertEquals("ENG-202", curso.getCodigo());
        assertEquals("Introduccion a Java", curso.getTitulo());
        assertEquals(20, curso.getCupoMaximo());
        assertEquals(fechaInicio, curso.getFechaInicio());
        assertEquals(EstadoCurso.BORRADOR, curso.getEstado());
        assertEquals(new BigDecimal("250000.00"), curso.getArancel());
    }

    @Test
    void rechazaCodigoConFormatoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> Curso.crear("eng-202", "Introduccion a Java", 20, fechaInicio, BigDecimal.ZERO));
    }

    @Test
    void rechazaTituloConMenosDeCincoCaracteres() {
        assertThrows(IllegalArgumentException.class,
                () -> Curso.crear("ENG-202", "Java", 20, fechaInicio, BigDecimal.ZERO));
    }

    @Test
    void rechazaCupoCeroONegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> Curso.crear("ENG-202", "Introduccion a Java", 0, fechaInicio, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> Curso.crear("ENG-202", "Introduccion a Java", -1, fechaInicio, BigDecimal.ZERO));
    }

    @Test
    void rechazaArancelNegativoPeroAceptaCero() {
        assertThrows(IllegalArgumentException.class,
                () -> Curso.crear("ENG-202", "Introduccion a Java", 20, fechaInicio, new BigDecimal("-0.01")));

        Curso gratuito = Curso.crear("ENG-203", "Curso gratuito", 20, fechaInicio, BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, gratuito.getArancel());
    }
    @Test
    void publicarCursoEnBorradorDevuelveUnaVersionPublicada() {
        Curso curso = Curso.crear("ENG-204", "Programacion avanzada", 25, fechaInicio, new BigDecimal("300000.00"));

        Curso publicado = curso.publicar();

        assertEquals(EstadoCurso.PUBLICADO, publicado.getEstado());
        assertEquals(curso.getId(), publicado.getId());
        assertEquals(EstadoCurso.BORRADOR, curso.getEstado());
    }

    @Test
    void noPermitePublicarUnCursoQueYaEstaPublicado() {
        Curso borrador = Curso.crear(
                "ENG-205",
                "Bases de datos",
                20,
                fechaInicio,
                new BigDecimal("200000.00"));

        Curso publicado = borrador.publicar();

        assertThrows(IllegalStateException.class, publicado::publicar);
    }

    @Test
    void reconstruirCursoConservaIdentidadEstadoYDatos() {
        UUID id = UUID.randomUUID();

        Curso curso = Curso.reconstruir(
                id,
                "ENG-206",
                "Programacion avanzada",
                25,
                fechaInicio,
                EstadoCurso.PUBLICADO,
                new BigDecimal("300000.00"));

        assertEquals(id, curso.getId());
        assertEquals("ENG-206", curso.getCodigo());
        assertEquals("Programacion avanzada", curso.getTitulo());
        assertEquals(25, curso.getCupoMaximo());
        assertEquals(fechaInicio, curso.getFechaInicio());
        assertEquals(EstadoCurso.PUBLICADO, curso.getEstado());
        assertEquals(new BigDecimal("300000.00"), curso.getArancel());
    }
}
