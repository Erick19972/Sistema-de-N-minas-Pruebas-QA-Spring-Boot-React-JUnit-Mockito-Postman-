package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rh.core.persistence.model.MovimientoLaboralEntity;

import java.util.List;

public interface MovimientoLaboralRepository extends JpaRepository<MovimientoLaboralEntity, Integer> {

    @Query("SELECT m FROM MovimientoLaboralEntity m WHERE m.activo = TRUE")
    List<MovimientoLaboralEntity> findAllActive();

}
