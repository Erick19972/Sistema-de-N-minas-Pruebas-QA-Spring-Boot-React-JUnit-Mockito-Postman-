package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposContratoEntity;

import java.util.List;

public interface NominaTiposContratoRepository extends JpaRepository<NominaTiposContratoEntity, Integer> {

    List<NominaTiposContratoEntity> findAllById(Long Id);

}
