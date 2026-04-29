package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoRegistroEntity;

import java.util.Optional;

@Repository
public interface TipoRegistroRepository extends JpaRepository<TipoRegistroEntity, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    Optional<TipoRegistroEntity> findByNombreIgnoreCase(String nombre);
}
