package curso.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Curso {
    private final UUID id;
    private final String codigo;
    private final String titulo;
    private final Integer cupoMaximo;
    private final LocalDate fechaInicio;
    private final EstadoCurso estado;
    private final BigDecimal arancel;

    private Curso(
            UUID id,
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            EstadoCurso estado,
            BigDecimal arancel) {
        this.id = id;
        this.codigo = codigo;
        this.titulo = titulo;
        this.cupoMaximo = cupoMaximo;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.arancel = arancel;
    }

    public static Curso crear(
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            BigDecimal arancel) {

        if (codigo == null || !codigo.matches("[A-Z]{3}-\\d{3}")) {
            throw new IllegalArgumentException("El código debe tener formato ABC-123");
        }
        if (titulo == null || titulo.trim().length() < 5) {
            throw new IllegalArgumentException("El título debe tener al menos 5 caracteres");
        }
        if (cupoMaximo == null || cupoMaximo <= 0) {
            throw new IllegalArgumentException("El cupo máximo debe ser mayor que cero");
        }
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }
        if (arancel == null || arancel.signum() < 0) {
            throw new IllegalArgumentException("El arancel no puede ser negativo");
        }



        return new Curso(
                UUID.randomUUID(),
                codigo,
                titulo.trim(),
                cupoMaximo,
                fechaInicio,
                EstadoCurso.BORRADOR,
                arancel);
    }

    public static Curso reconstruir(
            UUID id,
            String codigo,
            String titulo,
            Integer cupoMaximo,
            LocalDate fechaInicio,
            EstadoCurso estado,
            BigDecimal arancel) {

        if (id == null) {
            throw new IllegalArgumentException("El id del curso es obligatorio");
        }
        if (codigo == null || !codigo.matches("[A-Z]{3}-\\d{3}")) {
            throw new IllegalArgumentException("El código debe tener formato ABC-123");
        }
        if (titulo == null || titulo.trim().length() < 5) {
            throw new IllegalArgumentException("El título debe tener al menos 5 caracteres");
        }
        if (cupoMaximo == null || cupoMaximo <= 0) {
            throw new IllegalArgumentException("El cupo máximo debe ser mayor que cero");
        }
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado del curso es obligatorio");
        }
        if (arancel == null || arancel.signum() < 0) {
            throw new IllegalArgumentException("El arancel no puede ser negativo");
        }

        return new Curso(
                id,
                codigo,
                titulo.trim(),
                cupoMaximo,
                fechaInicio,
                estado,
                arancel);
    }
    public Curso publicar() {

        if (estado != EstadoCurso.BORRADOR) {
            throw new IllegalStateException("Solo se pueden publicar cursos en borrador");
        }

        return new Curso(
                this.id,
                this.codigo,
                this.titulo,
                this.cupoMaximo,
                this.fechaInicio,
                EstadoCurso.PUBLICADO,
                this.arancel);
    }

    public UUID getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getCupoMaximo() {
        return cupoMaximo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoCurso getEstado() {
        return estado;
    }

    public BigDecimal getArancel() {
        return arancel;
    }
}


