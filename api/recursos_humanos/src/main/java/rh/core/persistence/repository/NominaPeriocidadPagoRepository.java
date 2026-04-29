package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaPeriocidadPagoEntity;

import java.util.List;

public interface NominaPeriocidadPagoRepository extends JpaRepository<NominaPeriocidadPagoEntity, Integer> {

    List<NominaPeriocidadPagoEntity> findAll();

    List<NominaPeriocidadPagoEntity> findByDescripcion(String nombreRazon);

}
    