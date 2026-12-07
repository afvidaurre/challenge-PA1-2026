package ar.edu.undec.adapter.persistence.curso;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoJpaRepository extends JpaRepository<CursoEntity, UUID> {

    boolean existsByCodigo(String codigo);
}
