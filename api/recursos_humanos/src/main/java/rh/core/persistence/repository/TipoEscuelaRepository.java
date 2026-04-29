package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoEscuelaEntity;

@Repository
public interface TipoEscuelaRepository extends JpaRepository<TipoEscuelaEntity, Integer> {

    TipoEscuelaEntity findByNombre(String nombre);
}
