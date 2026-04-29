package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.TipoMovimientoRevisionNominaEntity;

@Repository
public interface TipoMovimientoRevisionRepository extends JpaRepository<TipoMovimientoRevisionNominaEntity,Long> {
}
