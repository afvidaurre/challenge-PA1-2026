package ar.edu.undec.adapter.persistence.curso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import curso.modelo.Curso;
import curso.modelo.EstadoCurso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cursos")
public class CursoEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true, length = 7)
    private String codigo;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private Integer cupoMaximo;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCurso estado;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal arancel;

    protected CursoEntity() {
        // Constructor requerido por JPA.
    }

    static CursoEntity desdeDominio(Curso curso) {
        CursoEntity entidad = new CursoEntity();
        entidad.id = curso.getId();
        entidad.codigo = curso.getCodigo();
        entidad.titulo = curso.getTitulo();
        entidad.cupoMaximo = curso.getCupoMaximo();
        entidad.fechaInicio = curso.getFechaInicio();
        entidad.estado = curso.getEstado();
        entidad.arancel = curso.getArancel();
        return entidad;
    }

    public UUID getId() {
        return id;
    }

    Curso aDominio() {
        return Curso.reconstruir(
                id,
                codigo,
                titulo,
                cupoMaximo,
                fechaInicio,
                estado,
                arancel);
    }
}
