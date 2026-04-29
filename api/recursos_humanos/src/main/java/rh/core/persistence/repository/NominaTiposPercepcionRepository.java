package rh.core.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rh.core.persistence.model.NominaTiposPercepcionEntity;

import java.util.List;

public interface NominaTiposPercepcionRepository extends JpaRepository<NominaTiposPercepcionEntity, Integer> {

    List<NominaTiposPercepcionEntity> findAllById(Long Id);

}
