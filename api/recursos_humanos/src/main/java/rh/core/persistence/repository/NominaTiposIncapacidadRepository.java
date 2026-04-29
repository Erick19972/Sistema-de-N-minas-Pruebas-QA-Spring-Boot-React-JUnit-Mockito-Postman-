package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposIncapacidadEntity;

import java.util.List;

public interface NominaTiposIncapacidadRepository extends JpaRepository<NominaTiposIncapacidadEntity, Integer> {

    List<NominaTiposIncapacidadEntity> findAllById(Long Id);

}
