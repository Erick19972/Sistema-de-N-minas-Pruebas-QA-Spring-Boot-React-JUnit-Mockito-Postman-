package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoAsistenciaEntity;

import java.util.Optional;

@Repository
public interface TipoAsistenciaRepository extends JpaRepository<TipoAsistenciaEntity, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<TipoAsistenciaEntity> findByNombreIgnoreCase(String nombre);
}
