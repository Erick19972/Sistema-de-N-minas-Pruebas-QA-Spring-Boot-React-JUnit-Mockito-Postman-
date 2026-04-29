package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaConceptoDeduccionesEntity;

import java.util.List;

public interface NominaConceptoDeduccionesRepository extends JpaRepository<NominaConceptoDeduccionesEntity, Integer> {

    List<NominaConceptoDeduccionesEntity> findAllById(Long Id);

}
