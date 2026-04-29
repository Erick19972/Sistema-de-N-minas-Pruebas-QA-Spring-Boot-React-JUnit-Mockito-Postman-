package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposRiesgoPuestoEntity;

import java.util.List;

public interface NominaTiposRiesgoPuestoRepository extends JpaRepository<NominaTiposRiesgoPuestoEntity, Integer> {

    List<NominaTiposRiesgoPuestoEntity> findAllById(Long Id);

}
