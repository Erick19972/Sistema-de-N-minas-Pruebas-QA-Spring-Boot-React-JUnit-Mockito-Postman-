package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rh.core.persistence.model.MotivosMovimientoEntity;
import rh.core.persistence.model.MovimientoLaboralEntity;

import java.util.List;

public interface MotivosMovimientoRepository extends JpaRepository<MotivosMovimientoEntity, Integer> {

    @Query("SELECT m FROM MotivosMovimientoEntity m WHERE m.tipoMotivo = :tipoMotivoId")
    List<MotivosMovimientoEntity> findByTipoMotivo( @Param("tipoMotivoId") String tipoMotivoId );

}
