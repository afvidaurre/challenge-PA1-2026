package ar.edu.undec.adapter.persistence.curso;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import curso.output.CursoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(CursoJpaRepositoryAdapter.class)
class CursoJpaRepositoryAdapterTest {

    @Autowired
    private CursoRepositoryPort cursoRepository;

    @Test
    void guardaCursoYPermiteBuscarloPorId() {
        Curso curso = crearCurso();

        Curso guardado = cursoRepository.guardar(curso);
        var resultado = cursoRepository.buscarPorId(guardado.getId());

        assertThat(resultado).isPresent();
        assertThat(resultado.orElseThrow().getId()).isEqualTo(curso.getId());
        assertThat(resultado.orElseThrow().getCodigo()).isEqualTo("JAV-101");
        assertThat(resultado.orElseThrow().getTitulo()).isEqualTo("Java inicial");
        assertThat(resultado.orElseThrow().getCupoMaximo()).isEqualTo(20);
        assertThat(resultado.orElseThrow().getFechaInicio()).isEqualTo(LocalDate.of(2027, 5, 10));
        assertThat(resultado.orElseThrow().getEstado()).isEqualTo(EstadoCurso.BORRADOR);
        assertThat(resultado.orElseThrow().getArancel()).isEqualByComparingTo("125000.00");
    }

    @Test
    void existePorCodigoIndicaSiElCursoEstaPersistido() {
        String codigo = "JAV-101";

        assertThat(cursoRepository.existePorCodigo(codigo)).isFalse();

        cursoRepository.guardar(crearCurso());

        assertThat(cursoRepository.existePorCodigo(codigo)).isTrue();
    }

    private Curso crearCurso() {
        return Curso.crear(
                "JAV-101",
                "Java inicial",
                20,
                LocalDate.of(2027, 5, 10),
                new BigDecimal("125000.00"));
    }
}

