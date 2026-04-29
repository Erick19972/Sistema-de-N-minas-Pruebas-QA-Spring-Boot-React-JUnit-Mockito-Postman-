package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.MovimientosRevisionNominaEntity;

import java.util.List;

@Repository
public interface MovimientosRevisionNominaRepository extends JpaRepository<MovimientosRevisionNominaEntity,Long> {

    List<MovimientosRevisionNominaEntity> findAllByPeriodoInicioAplicacion(Integer periodo);

}
