package ar.edu.undec.adapter.persistence.inscripcion;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import ar.edu.undec.adapter.persistence.curso.CursoJpaRepositoryAdapter;
import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import divisa.modelo.Moneda;
import inscripcion.modelo.EstadoInscripcion;
import inscripcion.modelo.Inscripcion;
import inscripcion.output.InscripcionRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({
        CursoJpaRepositoryAdapter.class,
        InscripcionJpaRepositoryAdapter.class
})
class InscripcionJpaRepositoryAdapterTest {

    @Autowired
    private CursoRepositoryPort cursoRepository;

    @Autowired
    private InscripcionRepositoryPort inscripcionRepository;

    @Test
    void guardaInscripcionYPermiteBuscarlaPorId() {
        Curso curso = crearCursoPublicadoYPersistido();
        LocalDateTime fechaInscripcion = LocalDateTime.of(2027, 5, 1, 10, 0);
        Inscripcion inscripcion = Inscripcion.crear(
                curso,
                "estudiante@example.com",
                "Ana Perez",
                fechaInscripcion,
                Moneda.USD);

        Inscripcion guardada = inscripcionRepository.guardar(inscripcion);
        var resultado = inscripcionRepository.buscarPorId(guardada.getId());

        assertThat(resultado).isPresent();

        Inscripcion recuperada = resultado.orElseThrow();
        assertThat(recuperada.getId()).isEqualTo(inscripcion.getId());
        assertThat(recuperada.getCurso().getId()).isEqualTo(curso.getId());
        assertThat(recuperada.getCurso().getCodigo()).isEqualTo("JAV-110");
        assertThat(recuperada.getEstudianteEmail()).isEqualTo("estudiante@example.com");
        assertThat(recuperada.getEstudianteNombre()).isEqualTo("Ana Perez");
        assertThat(recuperada.getFechaInscripcion()).isEqualTo(fechaInscripcion);
        assertThat(recuperada.getEstado()).isEqualTo(EstadoInscripcion.PENDIENTE_PAGO);
        assertThat(recuperada.getMontoAbonado()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(recuperada.getMonedaPago()).isEqualTo(Moneda.USD);
    }

    @Test
    void cuentaInscripcionesDelCursoSoloEnLosEstadosSolicitados() {
        Curso curso = crearCursoPublicadoYPersistido();
        LocalDateTime fechaInscripcion = LocalDateTime.of(2027, 5, 2, 10, 0);

        Inscripcion pendiente = Inscripcion.crear(
                curso,
                "pendiente@example.com",
                "Estudiante Pendiente",
                fechaInscripcion,
                Moneda.USD);
        Inscripcion confirmada = Inscripcion.reconstruir(
                java.util.UUID.randomUUID(),
                curso,
                "confirmada@example.com",
                "Estudiante Confirmado",
                fechaInscripcion,
                EstadoInscripcion.CONFIRMADA,
                new BigDecimal("150000.00"),
                Moneda.USD);
        Inscripcion cancelada = Inscripcion.reconstruir(
                java.util.UUID.randomUUID(),
                curso,
                "cancelada@example.com",
                "Estudiante Cancelado",
                fechaInscripcion,
                EstadoInscripcion.CANCELADA,
                BigDecimal.ZERO,
                Moneda.USD);

        inscripcionRepository.guardar(pendiente);
        inscripcionRepository.guardar(confirmada);
        inscripcionRepository.guardar(cancelada);

        long cantidad = inscripcionRepository.contarPorCursoYEstados(
                curso.getId(),
                Set.of(EstadoInscripcion.PENDIENTE_PAGO, EstadoInscripcion.CONFIRMADA));

        assertThat(cantidad).isEqualTo(2);
    }
    private Curso crearCursoPublicadoYPersistido() {
        Curso cursoBorrador = Curso.crear(
                "JAV-110",
                "Java intermedio",
                25,
                LocalDate.of(2027, 5, 15),
                new BigDecimal("150000.00"));
        Curso cursoPersistido = cursoRepository.guardar(cursoBorrador);

        return cursoRepository.guardar(cursoPersistido.publicar());
    }
}
