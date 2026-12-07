package ar.edu.undec.adapter.persistence.curso;

import java.util.Optional;
import java.util.UUID;

import curso.modelo.Curso;
import curso.output.CursoRepositoryPort;
import org.springframework.stereotype.Repository;

@Repository
public class CursoJpaRepositoryAdapter implements CursoRepositoryPort {

    private final CursoJpaRepository repository;

    public CursoJpaRepositoryAdapter(CursoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return repository.existsByCodigo(codigo);
    }

    @Override
    public Optional<Curso> buscarPorId(UUID id) {
        return repository.findById(id).map(CursoEntity::aDominio);
    }

    @Override
    public Curso guardar(Curso curso) {
        CursoEntity entidad = CursoEntity.desdeDominio(curso);
        return repository.save(entidad).aDominio();
    }
}